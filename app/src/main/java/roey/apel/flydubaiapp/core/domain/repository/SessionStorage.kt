package roey.apel.flydubaiapp.core.domain.repository

/** Holds the backend's JWT access token between app launches. */
interface SessionStorage {
    suspend fun getAccessToken(): String?
    suspend fun setAccessToken(token: String?)
}
