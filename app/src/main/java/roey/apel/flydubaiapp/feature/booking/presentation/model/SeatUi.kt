package roey.apel.flydubaiapp.feature.booking.presentation.model

import roey.apel.flydubaiapp.feature.booking.domain.model.Seat

enum class SeatUiStatus {
    AVAILABLE,
    BOOKED,
    SELECTED,
    MINE,
}

/** One cell of the seat map, with its label (e.g. "5C") and color state. */
data class SeatUi(
    val seat: Seat,
    val label: String,
    val status: SeatUiStatus,
)
