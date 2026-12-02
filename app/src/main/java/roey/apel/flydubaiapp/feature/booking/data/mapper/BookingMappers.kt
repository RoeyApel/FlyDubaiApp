package roey.apel.flydubaiapp.feature.booking.data.mapper

import kotlin.time.Instant
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.feature.booking.data.remote.model.BookingDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.CardDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.SeatMapDto
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus

// same thing
/** The API only lists taken seats, so this builds the whole grid and marks the taken ones. Seats are 1-based. */
fun SeatMapDto.toSeatMap(): SeatMap {
    val takenSeats = taken.associateBy { it.row to it.column }
    val seats = (1..rows).flatMap { row ->
        (1..columns).map { column ->
            val status = when (takenSeats[row to column]?.isMine) {
                null -> SeatStatus.AVAILABLE
                true -> SeatStatus.MINE
                false -> SeatStatus.BOOKED
            }
            Seat(row = row, column = column, status = status)
        }
    }
    return SeatMap(rows = rows, columns = columns, busType = BusType.valueOf(busType), seats = seats)
}

fun BookingDto.toBooking(): Booking = Booking(
    id = id,
    originCityName = ride.origin.name,
    destinationCityName = ride.destination.name,
    departureAt = Instant.parse(ride.departureAt),
    arrivalAt = Instant.parse(ride.arrivalAt),
    busCompanyName = ride.bus.company.name,
    seat = Seat(row = seat.row, column = seat.column, status = SeatStatus.MINE),
    amountPaid = payment.amount.toDouble(),
    cardLast4 = payment.cardLast4,
    transactionNumber = payment.transactionNumber,
)

fun PaymentCard.toCardDto(): CardDto = CardDto(
    number = number,
    holderName = holderName,
    expiryMonth = expiryMonth,
    expiryYear = expiryYear,
    cvv = cvv,
)
