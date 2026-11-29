package roey.apel.flydubaiapp.core.domain.repository

import kotlinx.coroutines.flow.Flow
import roey.apel.flydubaiapp.core.domain.model.User

/**
 * Holds the backend's JWT access token and the signed-in user between app launches. The stored
 * token is the single source of truth for whether the user is logged in: saving a session logs in,
 * clearing it logs out.
 */
interface SessionStorage {
    /** Emits whenever a session is saved or cleared. An expired token counts as logged out. */
    fun observeIsLoggedIn(): Flow<Boolean>

    /** The signed-in user, or null when logged out. Emits again whenever a session is saved or cleared. */
    fun observeUser(): Flow<User?>

    /** The token to send to the backend, or null when there is none. An expired token is cleared and not returned. */
    suspend fun getAccessToken(): String?

    /** Logs in: saves the token together with its user. */
    suspend fun saveSession(accessToken: String, user: User)

    /** Logs out: removes the token and the user. */
    suspend fun clearSession()
}
