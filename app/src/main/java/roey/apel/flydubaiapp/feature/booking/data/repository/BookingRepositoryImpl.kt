package roey.apel.flydubaiapp.feature.booking.data.repository

import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.feature.booking.data.remote.api.BookingApi
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository

@Single(binds = [BookingRepository::class])
class BookingRepositoryImpl(
    private val bookingApi: BookingApi,
    private val bookingDao: BookingDao,
) : BookingRepository {

    override suspend fun getRide(rideId: Int): Result<Ride, DataError.Network> =
        TODO("bookingApi.getRide(rideId).map { it.toRide() }")

    override suspend fun getSeatMap(rideId: Int): Result<SeatMap, DataError.Network> =
        TODO("bookingApi.getSeatMap(rideId).map { it.toSeatMap() }")

    override suspend fun purchaseSeat(rideId: Int, seat: Seat, card: PaymentCard): Result<Booking, DataError> =
        TODO("bookingApi.createBooking(...), then bookingDao.upsert(booking.toBookingEntity())")

    override fun observeBookings(): Flow<List<Booking>> =
        TODO("bookingDao.observeAll().map { entities -> entities.map { it.toBooking() } }")

    override suspend fun getBooking(bookingId: Int): Result<Booking, DataError.Local> =
        TODO("bookingDao.getById(bookingId), NOT_FOUND when missing")
}
