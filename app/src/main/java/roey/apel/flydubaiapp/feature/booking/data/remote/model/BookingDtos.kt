package roey.apel.flydubaiapp.feature.booking.data.remote.model

import kotlinx.serialization.Serializable
import roey.apel.flydubaiapp.core.data.remote.model.RideDto

/** `SeatMapResponse` from `GET /rides/:id/seats`. */
@Serializable
data class SeatMapDto(
    val rows: Int,
    val columns: Int,
    val busType: String,
    val taken: List<TakenSeatDto>,
)

@Serializable
data class TakenSeatDto(
    val row: Int,
    val column: Int,
    val isMine: Boolean,
)

/** Body of `POST /bookings`. */
@Serializable
data class CreateBookingRequestDto(
    val rideId: Int,
    val seatRow: Int,
    val seatColumn: Int,
    val card: CardDto,
)

@Serializable
data class CardDto(
    val number: String,
    val holderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val cvv: String,
)

/** `BookingResponse` from FlyDubaiBackend. */
@Serializable
data class BookingDto(
    val id: Int,
    val seat: SeatDto,
    val ride: RideDto,
    val payment: PaymentDto,
    val createdAt: String,
)

@Serializable
data class SeatDto(
    val row: Int,
    val column: Int,
)

@Serializable
data class PaymentDto(
    val transactionNumber: String,
    val amount: String,
    val cardLast4: String,
    val paidAt: String,
)
