package roey.apel.flydubaiapp.feature.booking.domain.usecase

import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import roey.apel.flydubaiapp.core.domain.util.errorOrNull
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard

class PaymentCardValidatorTest {

    private val validator = PaymentCardValidator()
    private val now = YearMonth.of(2026, 11)

    private val validCard = PaymentCard(
        number = "4242424242424242",
        holderName = "Roey Apel",
        expiryMonth = 12,
        expiryYear = 2028,
        cvv = "123",
    )

    @Test
    fun `a valid card passes`() {
        assertNull(validator.validate(validCard, now).errorOrNull())
    }

    @Test
    fun `blank holder name fails`() {
        assertEquals(PaymentCardError.EMPTY_HOLDER_NAME, validator.validateHolderName("  ").errorOrNull())
        assertNull(validator.validateHolderName("Roey").errorOrNull())
    }

    @Test
    fun `card number must be exactly 16 digits and pass the Luhn check`() {
        assertNull(validator.validateNumber("4242424242424242").errorOrNull())
        listOf(
            "", "4242", "4242424242424241", "4242 4242 4242 4242", "42424242424242424242",
            "4222222222222", "378282246310005", "424242424242",
        ).forEach { number ->
            assertEquals(number, PaymentCardError.INVALID_NUMBER, validator.validateNumber(number).errorOrNull())
        }
    }

    @Test
    fun `expiry is valid through the end of its month`() {
        assertNull(validator.validateExpiry(month = 11, year = 2026, now = now).errorOrNull())
        assertNull(validator.validateExpiry(month = 1, year = 2027, now = now).errorOrNull())
        assertEquals(PaymentCardError.EXPIRED, validator.validateExpiry(month = 10, year = 2026, now = now).errorOrNull())
        assertEquals(PaymentCardError.EXPIRED, validator.validateExpiry(month = 12, year = 2025, now = now).errorOrNull())
    }

    @Test
    fun `malformed expiry is invalid, not expired`() {
        listOf(0 to 2028, 13 to 2028, 6 to 0, 6 to 1999, 6 to 2101).forEach { (month, year) ->
            assertEquals(
                "$month/$year",
                PaymentCardError.INVALID_EXPIRY,
                validator.validateExpiry(month, year, now).errorOrNull(),
            )
        }
    }

    @Test
    fun `cvv must be 3 or 4 digits`() {
        assertNull(validator.validateCvv("123").errorOrNull())
        assertNull(validator.validateCvv("1234").errorOrNull())
        listOf("", "12", "12345", "12a").forEach { cvv ->
            assertEquals(cvv, PaymentCardError.INVALID_CVV, validator.validateCvv(cvv).errorOrNull())
        }
    }

    @Test
    fun `validate reports the first problem in form order`() {
        val card = validCard.copy(holderName = "", number = "1", cvv = "1")
        assertEquals(PaymentCardError.EMPTY_HOLDER_NAME, validator.validate(card, now).errorOrNull())
        assertEquals(PaymentCardError.INVALID_NUMBER, validator.validate(card.copy(holderName = "Roey"), now).errorOrNull())
    }
}
