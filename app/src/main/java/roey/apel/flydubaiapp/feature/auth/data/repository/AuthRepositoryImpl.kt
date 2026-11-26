package roey.apel.flydubaiapp.feature.auth.data.repository

import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import roey.apel.flydubaiapp.core.util.DataError
import roey.apel.flydubaiapp.core.util.EmptyResult
import roey.apel.flydubaiapp.feature.auth.data.remote.api.AuthApi
import roey.apel.flydubaiapp.feature.auth.domain.repository.AuthRepository

@Single(binds = [AuthRepository::class])
class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val sessionStorage: SessionStorage,
) : AuthRepository {

    override suspend fun login(email: String, password: String): EmptyResult<DataError.Network> =
        TODO("authApi.login(...), then sessionStorage.setAccessToken(response.accessToken)")

    override suspend fun register(name: String, email: String, password: String): EmptyResult<DataError.Network> =
        TODO("authApi.register(...), then sessionStorage.setAccessToken(response.accessToken)")
}
