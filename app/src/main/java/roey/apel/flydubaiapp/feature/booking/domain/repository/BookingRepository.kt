package roey.apel.flydubaiapp.feature.booking.domain.repository

import kotlinx.coroutines.flow.Flow
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap

/** Ride details and seats come from the backend. Purchased bookings are also saved in Room for trip history. */
interface BookingRepository {
    suspend fun getRide(rideId: Int): Result<Ride, DataError.Network>
    suspend fun getSeatMap(rideId: Int): Result<SeatMap, DataError.Network>
    suspend fun purchaseSeat(rideId: Int, seat: Seat, card: PaymentCard): Result<Booking, DataError>

    fun observeBookings(): Flow<List<Booking>>
    suspend fun getBooking(bookingId: Int): Result<Booking, DataError.Local>
}
