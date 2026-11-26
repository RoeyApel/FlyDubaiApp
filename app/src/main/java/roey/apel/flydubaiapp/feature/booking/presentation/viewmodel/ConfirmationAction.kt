package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

sealed interface ConfirmationAction {
    data object OnBackToHomeClick : ConfirmationAction
}
