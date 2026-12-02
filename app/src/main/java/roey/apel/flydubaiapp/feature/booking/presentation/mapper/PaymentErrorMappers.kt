package roey.apel.flydubaiapp.feature.booking.presentation.mapper

import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.feature.booking.domain.usecase.PaymentCardError

fun PaymentCardError.toUiText(): UiText {
    val resId = when (this) {
        PaymentCardError.EMPTY_HOLDER_NAME -> R.string.payment_error_name
        PaymentCardError.INVALID_NUMBER -> R.string.payment_error_number
        PaymentCardError.INVALID_EXPIRY -> R.string.payment_error_expiry_invalid
        PaymentCardError.EXPIRED -> R.string.payment_error_expired
        PaymentCardError.INVALID_CVV -> R.string.payment_error_cvv
    }
    return UiText.StringResource(resId)
}

/** On payment, 400 means the backend rejected the card (e.g. expired) or the ride has already departed. */
// you should make a sealed interface which implements the Error interface for the payment errors instead, there is no reason why .toPaymentUiText() should be available everywhere on DataError.
fun DataError.toPaymentUiText(): UiText = when (this) {
    DataError.Network.BAD_REQUEST -> UiText.StringResource(R.string.payment_error_rejected)
    else -> toUiText()
}
