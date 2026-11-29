package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface PaymentEvent {
    data class NavigateToConfirmation(val bookingId: Int) : PaymentEvent
    data object NavigateBack : PaymentEvent
    data class ShowError(val message: UiText) : PaymentEvent
}
