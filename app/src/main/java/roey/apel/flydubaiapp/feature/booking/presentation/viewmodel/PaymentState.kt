package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

data class PaymentState(
    val fullName: String = "",
    val cardNumber: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val formattedPrice: String = "",
    val isPaying: Boolean = false,
)
