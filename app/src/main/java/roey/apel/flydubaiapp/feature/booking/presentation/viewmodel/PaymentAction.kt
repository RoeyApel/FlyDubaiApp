package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

sealed interface PaymentAction {
    data class OnFullNameChange(val fullName: String) : PaymentAction
    data class OnCardNumberChange(val cardNumber: String) : PaymentAction
    data class OnExpiryChange(val expiry: String) : PaymentAction
    data class OnCvvChange(val cvv: String) : PaymentAction
    data object OnPayClick : PaymentAction
    data object OnBackClick : PaymentAction
}
