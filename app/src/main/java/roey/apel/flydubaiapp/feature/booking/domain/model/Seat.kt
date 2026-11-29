package roey.apel.flydubaiapp.feature.booking.domain.model

data class Seat(
    val row: Int,
    val column: Int,
    val status: SeatStatus,
)
