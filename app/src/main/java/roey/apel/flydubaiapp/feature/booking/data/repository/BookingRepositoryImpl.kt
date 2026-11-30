package roey.apel.flydubaiapp.feature.booking.data.repository

import android.database.SQLException
import android.database.sqlite.SQLiteFullException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.data.mapper.toRide
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.map
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.feature.booking.data.mapper.toBooking
import roey.apel.flydubaiapp.feature.booking.data.mapper.toBookingEntity
import roey.apel.flydubaiapp.feature.booking.data.mapper.toCardDto
import roey.apel.flydubaiapp.feature.booking.data.mapper.toSeatMap
import roey.apel.flydubaiapp.feature.booking.data.remote.api.BookingApi
import roey.apel.flydubaiapp.feature.booking.data.remote.model.CreateBookingRequestDto
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository

@Single(binds = [BookingRepository::class])
class BookingRepositoryImpl(
    private val bookingApi: BookingApi,
    private val bookingDao: BookingDao,
    private val sessionStorage: SessionStorage,
) : BookingRepository {

    override suspend fun getRide(rideId: Int): Result<Ride, DataError.Network> =
        bookingApi.getRide(rideId).map { it.toRide() }

    override suspend fun getSeatMap(rideId: Int): Result<SeatMap, DataError.Network> =
        bookingApi.getSeatMap(rideId).map { it.toSeatMap() }

    override suspend fun purchaseSeat(rideId: Int, seat: Seat, card: PaymentCard): Result<Booking, DataError> {
        val request = CreateBookingRequestDto(
            rideId = rideId,
            seatRow = seat.row,
            seatColumn = seat.column,
            card = card.toCardDto(),
        )
        return when (val result = bookingApi.createBooking(request)) {
            is Result.Error -> result
            is Result.Success -> saveBooking(result.data.toBooking())
        }
    }

    /** Only the signed-in user's trips. Switching accounts switches the list; logged out is empty. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeBookings(): Flow<List<Booking>> =
        sessionStorage.observeUser().flatMapLatest { user ->
            if (user == null) {
                flowOf(emptyList())
            } else {
                bookingDao.observeAll(user.id).map { entities -> entities.map { it.toBooking() } }
            }
        }

    override suspend fun getBooking(bookingId: Int): Result<Booking, DataError.Local> {
        val user = sessionStorage.observeUser().first() ?: return Result.Error(DataError.Local.NOT_FOUND)
        return bookingDao.getById(user.id, bookingId)
            ?.let { Result.Success(it.toBooking()) }
            ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    /** The purchased booking is also kept in Room, under the buyer's account, so the trip history works offline. */
    private suspend fun saveBooking(booking: Booking): Result<Booking, DataError.Local> {
        // The session can only vanish mid-purchase when it expired, and the 401 handling then logs the user out.
        val user = sessionStorage.observeUser().first() ?: return Result.Error(DataError.Local.UNKNOWN)

        return try {
            bookingDao.upsert(booking.toBookingEntity(userId = user.id))
            Result.Success(booking)
        } catch (e: SQLiteFullException) {
            Result.Error(DataError.Local.DISK_FULL)
        } catch (e: SQLException) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
