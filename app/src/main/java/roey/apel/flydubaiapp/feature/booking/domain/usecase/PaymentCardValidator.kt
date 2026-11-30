package roey.apel.flydubaiapp.feature.booking.domain.usecase

import java.time.YearMonth
import java.time.ZoneOffset
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.util.EmptyResult
import roey.apel.flydubaiapp.core.domain.util.Error
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard

enum class PaymentCardError : Error {
    EMPTY_HOLDER_NAME,
    INVALID_NUMBER,
    INVALID_EXPIRY,
    EXPIRED,
    INVALID_CVV,
}

/** Client-side checks for quick feedback. The backend validates again (Luhn, expiry, CVV). */
@Single
class PaymentCardValidator {

    /** Returns the first [PaymentCardError] found, checking name, number, expiry and CVV in that order. */
    fun validate(card: PaymentCard, now: YearMonth = currentMonth()): EmptyResult<PaymentCardError> =
        listOf(
            validateHolderName(card.holderName),
            validateNumber(card.number),
            validateExpiry(card.expiryMonth, card.expiryYear, now),
            validateCvv(card.cvv),
        ).firstOrNull { it is Result.Error } ?: Result.Success(Unit)

    fun validateHolderName(holderName: String): EmptyResult<PaymentCardError> =
        validIf(holderName.isNotBlank()) { PaymentCardError.EMPTY_HOLDER_NAME }

    /** Exactly 16 digits that pass the Luhn check, the same rule as the backend. */
    fun validateNumber(number: String): EmptyResult<PaymentCardError> =
        validIf(number.length == NUMBER_LENGTH && number.all(Char::isDigit) && passesLuhn(number)) {
            PaymentCardError.INVALID_NUMBER
        }

    /** A card is valid through the last day of its expiry month, in UTC like the backend. */
    fun validateExpiry(month: Int, year: Int, now: YearMonth = currentMonth()): EmptyResult<PaymentCardError> =
        when {
            month !in 1..12 || year !in YEARS -> Result.Error(PaymentCardError.INVALID_EXPIRY)
            YearMonth.of(year, month).isBefore(now) -> Result.Error(PaymentCardError.EXPIRED)
            else -> Result.Success(Unit)
        }

    fun validateCvv(cvv: String): EmptyResult<PaymentCardError> =
        validIf(cvv.length in CVV_LENGTHS && cvv.all(Char::isDigit)) { PaymentCardError.INVALID_CVV }

    private fun passesLuhn(number: String): Boolean {
        val sum = number.reversed().mapIndexed { index, char ->
            val digit = char.digitToInt()
            if (index % 2 == 1) (digit * 2).let { if (it > 9) it - 9 else it } else digit
        }.sum()
        return sum % 10 == 0
    }

    private inline fun validIf(isValid: Boolean, error: () -> PaymentCardError): EmptyResult<PaymentCardError> =
        if (isValid) Result.Success(Unit) else Result.Error(error())

    private fun currentMonth(): YearMonth = YearMonth.now(ZoneOffset.UTC)

    private companion object {
        const val NUMBER_LENGTH = 16
        val CVV_LENGTHS = 3..4
        val YEARS = 2000..2100
    }
}
