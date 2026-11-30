package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

/** [cardNumber] and [expiry] hold digits only ("4242…", "1228"); the screen formats them for display. */
data class PaymentState(
    val fullName: String = "",
    val cardNumber: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val seatLabel: String = "",
    val formattedPrice: String = "",
    val fullNameError: UiText? = null,
    val cardNumberError: UiText? = null,
    val expiryError: UiText? = null,
    val cvvError: UiText? = null,
    val canPay: Boolean = false,
    val isPaying: Boolean = false,
)
