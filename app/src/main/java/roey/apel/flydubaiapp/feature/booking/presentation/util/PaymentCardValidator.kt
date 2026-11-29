package roey.apel.flydubaiapp.feature.booking.presentation.util

import roey.apel.flydubaiapp.core.util.EmptyResult
import roey.apel.flydubaiapp.core.util.Error
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard

// TODO: same thing, domain usecase
enum class PaymentCardError : Error {
    EMPTY_HOLDER_NAME,
    INVALID_NUMBER,
    EXPIRED,
    INVALID_CVV,
}

/** Client-side checks for quick feedback. The backend validates again (Luhn, expiry, CVV). */
object PaymentCardValidator {
    fun validate(card: PaymentCard): EmptyResult<PaymentCardError> =
        TODO("Return the first PaymentCardError found, or Result.Success(Unit)")
}
