package roey.apel.flydubaiapp.feature.auth.presentation.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import roey.apel.flydubaiapp.core.util.errorOrNull

class AuthInputValidatorTest {

    @Test
    fun `valid email passes, surrounding spaces are ignored`() {
        assertNull(AuthInputValidator.validateEmail("roey@example.com").errorOrNull())
        assertNull(AuthInputValidator.validateEmail("  roey@example.com ").errorOrNull())
    }

    @Test
    fun `malformed emails fail`() {
        listOf("", "roey", "roey@", "roey@example", "@example.com", "ro ey@example.com").forEach { email ->
            assertEquals(email, AuthInputError.INVALID_EMAIL, AuthInputValidator.validateEmail(email).errorOrNull())
        }
    }

    @Test
    fun `login password only has to be non-empty`() {
        assertEquals(AuthInputError.PASSWORD_REQUIRED, AuthInputValidator.validateLoginPassword("").errorOrNull())
        assertNull(AuthInputValidator.validateLoginPassword("x").errorOrNull())
    }

    @Test
    fun `new password must match the backend length limits`() {
        val min = AuthInputValidator.PASSWORD_MIN_LENGTH
        val max = AuthInputValidator.PASSWORD_MAX_LENGTH

        assertEquals(
            AuthInputError.PASSWORD_TOO_SHORT,
            AuthInputValidator.validateNewPassword("a".repeat(min - 1)).errorOrNull(),
        )
        assertNull(AuthInputValidator.validateNewPassword("a".repeat(min)).errorOrNull())
        assertNull(AuthInputValidator.validateNewPassword("a".repeat(max)).errorOrNull())
        assertEquals(
            AuthInputError.PASSWORD_TOO_LONG,
            AuthInputValidator.validateNewPassword("a".repeat(max + 1)).errorOrNull(),
        )
    }

    @Test
    fun `blank name fails`() {
        assertEquals(AuthInputError.NAME_REQUIRED, AuthInputValidator.validateName("   ").errorOrNull())
        assertNull(AuthInputValidator.validateName("Roey").errorOrNull())
    }
}
