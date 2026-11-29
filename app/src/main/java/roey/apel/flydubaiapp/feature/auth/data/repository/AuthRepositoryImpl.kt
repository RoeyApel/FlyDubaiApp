package roey.apel.flydubaiapp.feature.auth.data.repository

import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.map
import roey.apel.flydubaiapp.core.domain.util.onSuccess
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.feature.auth.data.mapper.toUser
import roey.apel.flydubaiapp.feature.auth.data.remote.api.AuthApi
import roey.apel.flydubaiapp.feature.auth.data.remote.model.AuthResponseDto
import roey.apel.flydubaiapp.feature.auth.data.remote.model.LoginRequestDto
import roey.apel.flydubaiapp.feature.auth.data.remote.model.RegisterRequestDto
import roey.apel.flydubaiapp.feature.auth.domain.repository.AuthRepository

@Single(binds = [AuthRepository::class])
class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val sessionStorage: SessionStorage,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User, DataError.Network> =
        authApi.login(LoginRequestDto(email = email, password = password)).saveSession()

    override suspend fun register(name: String, email: String, password: String): Result<User, DataError.Network> =
        authApi.register(RegisterRequestDto(email = email, password = password, name = name)).saveSession()

    private suspend fun Result<AuthResponseDto, DataError.Network>.saveSession(): Result<User, DataError.Network> =
        onSuccess { response -> sessionStorage.saveSession(response.accessToken, response.user.toUser()) }
            .map { response -> response.user.toUser() }
}
