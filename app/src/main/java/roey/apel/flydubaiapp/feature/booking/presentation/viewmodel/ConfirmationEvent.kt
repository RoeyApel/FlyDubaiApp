package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

sealed interface ConfirmationEvent {
    data object NavigateToHome : ConfirmationEvent
}
