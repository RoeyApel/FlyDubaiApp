package roey.apel.flydubaiapp.core.data.remote.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Instant
import kotlin.time.Duration.Companion.seconds
import java.util.Base64

class JwtExpiryTest {

    private val now = Instant.parse("2026-11-26T12:00:00Z")

    @Test
    fun `reads the exp claim`() {
        val token = jwt("""{"sub":1,"exp":${now.epochSeconds}}""")

        assertEquals(now, JwtExpiry.expiresAt(token))
    }

    @Test
    fun `token is expired at and after exp`() {
        val token = jwt("""{"sub":1,"exp":${now.epochSeconds}}""")

        assertFalse(JwtExpiry.isExpired(token, now - 1.seconds))
        assertTrue(JwtExpiry.isExpired(token, now))
        assertTrue(JwtExpiry.isExpired(token, now + 1.seconds))
    }

    @Test
    fun `token without exp is not treated as expired`() {
        val token = jwt("""{"sub":1}""")

        assertNull(JwtExpiry.expiresAt(token))
        assertFalse(JwtExpiry.isExpired(token, now))
    }

    @Test
    fun `malformed tokens have no expiry and do not crash`() {
        listOf("", "not-a-jwt", "a.%%%.c", "a.${base64("not json")}.c").forEach { token ->
            assertNull(token, JwtExpiry.expiresAt(token))
            assertFalse(token, JwtExpiry.isExpired(token, now))
        }
    }

    /** Builds an unsigned JWT the way the backend encodes it: Base64URL without padding. */
    private fun jwt(payloadJson: String): String =
        "${base64("""{"alg":"HS256","typ":"JWT"}""")}.${base64(payloadJson)}.signature"

    private fun base64(value: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray())
}
