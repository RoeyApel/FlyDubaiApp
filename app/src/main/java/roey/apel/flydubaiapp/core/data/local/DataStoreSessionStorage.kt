package roey.apel.flydubaiapp.core.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import roey.apel.flydubaiapp.core.data.remote.api.JwtExpiry

@Single(binds = [SessionStorage::class])
class DataStoreSessionStorage(
    private val dataStore: DataStore<Preferences>,
) : SessionStorage {

    private val storedPreferences: Flow<Preferences> = dataStore.data
        // An unreadable file means there is no usable session, so the user signs in again.
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    override fun observeIsLoggedIn(): Flow<Boolean> =
        storedPreferences
            .map { preferences -> preferences[ACCESS_TOKEN_KEY].isUsable() }
            .distinctUntilChanged()

    override fun observeUser(): Flow<User?> =
        storedPreferences
            .map { preferences ->
                val token = preferences[ACCESS_TOKEN_KEY]
                val id = preferences[USER_ID_KEY]
                val name = preferences[USER_NAME_KEY]
                val email = preferences[USER_EMAIL_KEY]
                if (token.isUsable() && id != null && name != null && email != null) {
                    User(id = id, name = name, email = email)
                } else {
                    null
                }
            }
            .distinctUntilChanged()

    override suspend fun getAccessToken(): String? {
        val token = storedPreferences.first()[ACCESS_TOKEN_KEY] ?: return null
        if (JwtExpiry.isExpired(token)) {
            // Clearing it makes observeIsLoggedIn() emit false, which sends the user back to login.
            clearSession()
            return null
        }
        return token
    }

    override suspend fun saveSession(accessToken: String, user: User) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[USER_ID_KEY] = user.id
            preferences[USER_NAME_KEY] = user.name
            preferences[USER_EMAIL_KEY] = user.email
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_EMAIL_KEY)
        }
    }

    private fun String?.isUsable(): Boolean = this != null && !JwtExpiry.isExpired(this)

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        val USER_ID_KEY = intPreferencesKey("user_id")
        val USER_NAME_KEY = stringPreferencesKey("user_name")
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
    }
}
