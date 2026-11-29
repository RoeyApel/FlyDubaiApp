package roey.apel.flydubaiapp.feature.auth.domain.repository

import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.DataError

/**
 * Signs the user in against FlyDubaiBackend and keeps the returned token and user in SessionStorage.
 * Both calls return the signed-in [User]; later screens can also observe it through SessionStorage.
 */
interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User, DataError.Network>
    suspend fun register(name: String, email: String, password: String): Result<User, DataError.Network>
}
