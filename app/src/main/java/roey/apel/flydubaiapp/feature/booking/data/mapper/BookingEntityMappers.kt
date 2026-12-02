package roey.apel.flydubaiapp.feature.booking.data.mapper

import kotlin.time.Instant
import roey.apel.flydubaiapp.feature.booking.data.local.model.BookingEntity
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus

// same thing, .toDomain() or .toEntity()
fun BookingEntity.toBooking(): Booking = Booking(
    id = id,
    originCityName = originCityName,
    destinationCityName = destinationCityName,
    departureAt = Instant.fromEpochMilliseconds(departureAtEpochMillis),
    arrivalAt = Instant.fromEpochMilliseconds(arrivalAtEpochMillis),
    busCompanyName = busCompanyName,
    // Every stored booking is a seat the user bought.
    seat = Seat(row = seatRow, column = seatColumn, status = SeatStatus.MINE),
    amountPaid = amountPaid.toDouble(),
    cardLast4 = cardLast4,
    transactionNumber = transactionNumber,
)

fun Booking.toBookingEntity(userId: Int): BookingEntity = BookingEntity(
    id = id,
    userId = userId,
    originCityName = originCityName,
    destinationCityName = destinationCityName,
    departureAtEpochMillis = departureAt.toEpochMilliseconds(),
    arrivalAtEpochMillis = arrivalAt.toEpochMilliseconds(),
    busCompanyName = busCompanyName,
    seatRow = seat.row,
    seatColumn = seat.column,
    amountPaid = amountPaid.toString(),
    cardLast4 = cardLast4,
    transactionNumber = transactionNumber,
)
