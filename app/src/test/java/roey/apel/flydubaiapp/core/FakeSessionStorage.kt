package roey.apel.flydubaiapp.core

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

/** An in-memory session: [user] is the signed-in account, or null when logged out. */
class FakeSessionStorage(initialUser: User? = null) : SessionStorage {

    val user = MutableStateFlow(initialUser)
    var clearSessionCalls = 0
        private set

    override fun observeIsLoggedIn(): Flow<Boolean> = user.map { it != null }

    override fun observeUser(): Flow<User?> = user

    override suspend fun getAccessToken(): String? = if (user.value != null) "token" else null

    override suspend fun saveSession(accessToken: String, user: User) {
        this.user.value = user
    }

    override suspend fun clearSession() {
        clearSessionCalls++
        user.value = null
    }
}

val TestUser = User(id = 5, name = "Roey Apel", email = "roey@example.com")
