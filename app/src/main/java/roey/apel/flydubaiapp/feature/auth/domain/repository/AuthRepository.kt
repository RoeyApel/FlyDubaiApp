package roey.apel.flydubaiapp.feature.auth.domain.repository

import roey.apel.flydubaiapp.core.util.DataError
import roey.apel.flydubaiapp.core.util.EmptyResult

/** Signs the user in against FlyDubaiBackend and keeps the returned token in SessionStorage. */
interface AuthRepository {
    // TODO: good, the only problem is that you don't make the user data accessible to the frontend after logging in
    suspend fun login(email: String, password: String): EmptyResult<DataError.Network>
    suspend fun register(name: String, email: String, password: String): EmptyResult<DataError.Network>
}
