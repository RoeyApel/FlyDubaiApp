package roey.apel.flydubaiapp.core.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Holds the backend's JWT access token between app launches. The stored token is the single
 * source of truth for whether the user is logged in: saving it logs in, clearing it logs out.
 */
interface SessionStorage {
    /** Emits whenever the token is saved or cleared. An expired token counts as logged out. */
    fun observeIsLoggedIn(): Flow<Boolean>

    /** The token to send to the backend, or null when there is none. An expired token is cleared and not returned. */
    suspend fun getAccessToken(): String?

    /** Saves the token, or clears it (logs out) when [token] is null. */
    suspend fun setAccessToken(token: String?)
}
