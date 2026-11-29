package roey.apel.flydubaiapp.feature.booking.domain.usecase

import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.util.EmptyResult
import roey.apel.flydubaiapp.core.domain.util.Error
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard

enum class PaymentCardError : Error {
    EMPTY_HOLDER_NAME,
    INVALID_NUMBER,
    EXPIRED,
    INVALID_CVV,
}

/** Client-side checks for quick feedback. The backend validates again (Luhn, expiry, CVV). */
@Single
class PaymentCardValidator {
    fun validate(card: PaymentCard): EmptyResult<PaymentCardError> =
        TODO("Return the first PaymentCardError found, or Result.Success(Unit)")
}
