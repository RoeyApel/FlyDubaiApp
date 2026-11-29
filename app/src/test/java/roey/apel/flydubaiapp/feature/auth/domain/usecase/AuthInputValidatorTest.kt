package roey.apel.flydubaiapp.feature.auth.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import roey.apel.flydubaiapp.core.domain.util.errorOrNull

class AuthInputValidatorTest {

    private val validator = AuthInputValidator()

    @Test
    fun `valid email passes, surrounding spaces are ignored`() {
        assertNull(validator.validateEmail("roey@example.com").errorOrNull())
        assertNull(validator.validateEmail("  roey@example.com ").errorOrNull())
    }

    @Test
    fun `malformed emails fail`() {
        listOf("", "roey", "roey@", "roey@example", "@example.com", "ro ey@example.com").forEach { email ->
            assertEquals(email, AuthInputError.INVALID_EMAIL, validator.validateEmail(email).errorOrNull())
        }
    }

    @Test
    fun `login password only has to be non-empty`() {
        assertEquals(AuthInputError.PASSWORD_REQUIRED, validator.validateLoginPassword("").errorOrNull())
        assertNull(validator.validateLoginPassword("x").errorOrNull())
    }

    @Test
    fun `new password must match the backend length limits`() {
        val min = AuthInputValidator.PASSWORD_MIN_LENGTH
        val max = AuthInputValidator.PASSWORD_MAX_LENGTH

        assertEquals(
            AuthInputError.PASSWORD_TOO_SHORT,
            validator.validateNewPassword("a".repeat(min - 1)).errorOrNull(),
        )
        assertNull(validator.validateNewPassword("a".repeat(min)).errorOrNull())
        assertNull(validator.validateNewPassword("a".repeat(max)).errorOrNull())
        assertEquals(
            AuthInputError.PASSWORD_TOO_LONG,
            validator.validateNewPassword("a".repeat(max + 1)).errorOrNull(),
        )
    }

    @Test
    fun `blank name fails`() {
        assertEquals(AuthInputError.NAME_REQUIRED, validator.validateName("   ").errorOrNull())
        assertNull(validator.validateName("Roey").errorOrNull())
    }
}
