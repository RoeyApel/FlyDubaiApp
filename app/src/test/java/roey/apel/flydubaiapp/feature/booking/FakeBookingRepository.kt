package roey.apel.flydubaiapp.feature.booking

import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository

val TestRide = Ride(
    id = 7,
    origin = City(1, "Tel Aviv"),
    destination = City(2, "Jerusalem"),
    departureAt = Instant.parse("2026-12-02T09:00:00Z"),
    arrivalAt = Instant.parse("2026-12-02T10:00:00Z"),
    durationMinutes = 60,
    price = 33.5,
    busCompanyName = "Egged",
    busType = BusType.AC_SLEEPER_2_2,
)

/** A 2-row, 4-column bus: 1B is booked by someone else, 2D was bought by the user, the rest are free. */
val TestSeatMap = SeatMap(
    rows = 2,
    columns = 4,
    busType = BusType.AC_SLEEPER_2_2,
    seats = (1..2).flatMap { row ->
        (1..4).map { column ->
            val status = when {
                row == 1 && column == 2 -> SeatStatus.BOOKED
                row == 2 && column == 4 -> SeatStatus.MINE
                else -> SeatStatus.AVAILABLE
            }
            Seat(row, column, status)
        }
    },
)

val TestBooking = Booking(
    id = 12,
    originCityName = "Tel Aviv",
    destinationCityName = "Jerusalem",
    departureAt = Instant.parse("2026-12-02T09:00:00Z"),
    arrivalAt = Instant.parse("2026-12-02T10:00:00Z"),
    busCompanyName = "Egged",
    seat = Seat(row = 1, column = 3, status = SeatStatus.MINE),
    amountPaid = 33.5,
    cardLast4 = "4242",
    transactionNumber = "TXN-8F3K2Q9D",
)

class FakeBookingRepository : BookingRepository {
    var ride: Result<Ride, DataError.Network> = Result.Success(TestRide)
    var seatMap: Result<SeatMap, DataError.Network> = Result.Success(TestSeatMap)
    var purchaseResult: Result<Booking, DataError> = Result.Success(TestBooking)
    var bookingResult: Result<Booking, DataError.Local> = Result.Success(TestBooking)
    val bookings = MutableStateFlow<List<Booking>>(emptyList())

    var purchasedRideId: Int? = null
    var purchasedSeat: Seat? = null
    var purchasedCard: PaymentCard? = null

    override suspend fun getRide(rideId: Int): Result<Ride, DataError.Network> = ride

    override suspend fun getSeatMap(rideId: Int): Result<SeatMap, DataError.Network> = seatMap

    override suspend fun purchaseSeat(rideId: Int, seat: Seat, card: PaymentCard): Result<Booking, DataError> {
        purchasedRideId = rideId
        purchasedSeat = seat
        purchasedCard = card
        return purchaseResult
    }

    override fun observeBookings(): Flow<List<Booking>> = bookings

    override suspend fun getBooking(bookingId: Int): Result<Booking, DataError.Local> = bookingResult
}
