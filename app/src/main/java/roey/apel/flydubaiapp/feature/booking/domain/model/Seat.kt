package roey.apel.flydubaiapp.feature.booking.domain.model

data class Seat(
    val row: Int,
    val column: Int,
    val status: SeatStatus,
) {
    /** True when [other] is the same row and column, whatever its status. */
    fun isSamePlaceAs(other: Seat?): Boolean = other != null && row == other.row && column == other.column
}
