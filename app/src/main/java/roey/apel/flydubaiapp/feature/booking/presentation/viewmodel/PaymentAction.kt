package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

sealed interface PaymentAction {
    data class OnFullNameChange(val fullName: String) : PaymentAction
    data class OnCardNumberChange(val cardNumber: String) : PaymentAction
    data class OnExpiryChange(val expiry: String) : PaymentAction
    data class OnCvvChange(val cvv: String) : PaymentAction
    data object OnFullNameFocusLost : PaymentAction
    data object OnCardNumberFocusLost : PaymentAction
    data object OnExpiryFocusLost : PaymentAction
    data object OnCvvFocusLost : PaymentAction
    data object OnPayClick : PaymentAction
}
