package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import roey.apel.flydubaiapp.feature.booking.domain.model.Seat

sealed interface SeatSelectionAction {
    data class OnSeatClick(val seat: Seat) : SeatSelectionAction
    data object OnBuyClick : SeatSelectionAction
    data object OnRetryClick : SeatSelectionAction
    /** The screen became visible again, e.g. back from payment or from the background. */
    data object OnScreenResume : SeatSelectionAction
}
