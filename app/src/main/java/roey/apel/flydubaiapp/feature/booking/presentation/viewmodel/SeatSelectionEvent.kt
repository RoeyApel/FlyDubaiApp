package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface SeatSelectionEvent {
    data class NavigateToPayment(val rideId: Int, val seatRow: Int, val seatColumn: Int) : SeatSelectionEvent
    data object NavigateBack : SeatSelectionEvent
    data class ShowError(val message: UiText) : SeatSelectionEvent
}
