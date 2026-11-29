package roey.apel.flydubaiapp.core.data.local

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.time.Instant
import java.util.Base64

/**
 * Reads the expiry (`exp` claim) of a JWT on the device. The signature is not checked:
 * that's the backend's job. This only avoids treating a token as valid after it has expired.
 */
internal object JwtExpiry {

    /** When the token expires, or null if it has no readable `exp` claim. */
    fun expiresAt(token: String): Instant? = try {
        token.split('.')
            .getOrNull(1)
            ?.let { payload -> String(Base64.getUrlDecoder().decode(payload), Charsets.UTF_8) }
            ?.let { json -> Json.parseToJsonElement(json).jsonObject["exp"]?.jsonPrimitive?.longOrNull }
            ?.let(Instant::ofEpochSecond)
    } catch (e: IllegalArgumentException) {
        // Bad Base64 or JSON (SerializationException is an IllegalArgumentException).
        null
    }

    /** A token without a readable expiry is not treated as expired; the backend will reject it if it's invalid. */
    fun isExpired(token: String, now: Instant = Instant.now()): Boolean =
        expiresAt(token)?.let { !now.isBefore(it) } ?: false
}

// TODO: this file doesnt exactly belong here