package roey.apel.flydubaiapp.core.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import java.io.IOException

@Single(binds = [SessionStorage::class])
class DataStoreSessionStorage(
    private val dataStore: DataStore<Preferences>,
) : SessionStorage {

    private val storedToken: Flow<String?> = dataStore.data
        // An unreadable file means there is no usable session, so the user signs in again.
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { preferences -> preferences[ACCESS_TOKEN_KEY] }

    override fun observeIsLoggedIn(): Flow<Boolean> =
        storedToken
            .map { token -> token != null && !JwtExpiry.isExpired(token) }
            .distinctUntilChanged()

    override suspend fun getAccessToken(): String? {
        val token = storedToken.first() ?: return null
        if (JwtExpiry.isExpired(token)) {
            // Clearing it makes observeIsLoggedIn() emit false, which sends the user back to login.
            setAccessToken(null)
            return null
        }
        return token
    }

    override suspend fun setAccessToken(token: String?) {
        dataStore.edit { preferences ->
            if (token == null) {
                preferences.remove(ACCESS_TOKEN_KEY)
            } else {
                preferences[ACCESS_TOKEN_KEY] = token
            }
        }
    }

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    }
}
