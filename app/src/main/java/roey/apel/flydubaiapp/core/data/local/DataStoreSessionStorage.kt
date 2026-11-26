package roey.apel.flydubaiapp.core.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

@Single(binds = [SessionStorage::class])
class DataStoreSessionStorage(
    private val dataStore: DataStore<Preferences>,
) : SessionStorage {

    override suspend fun getAccessToken(): String? = TODO("Read the token from dataStore")

    override suspend fun setAccessToken(token: String?) {
        TODO("Write (or clear when null) the token in dataStore")
    }
}
