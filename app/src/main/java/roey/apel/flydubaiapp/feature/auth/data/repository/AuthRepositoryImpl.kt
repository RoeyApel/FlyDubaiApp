package roey.apel.flydubaiapp.feature.auth.data.repository

import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
import roey.apel.flydubaiapp.core.util.DataError
import roey.apel.flydubaiapp.core.util.EmptyResult
import roey.apel.flydubaiapp.core.util.Result
import roey.apel.flydubaiapp.core.util.asEmptyResult
import roey.apel.flydubaiapp.core.util.onSuccess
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

    override suspend fun login(email: String, password: String): EmptyResult<DataError.Network> =
        authApi.login(LoginRequestDto(email = email, password = password)).saveSession()

    override suspend fun register(name: String, email: String, password: String): EmptyResult<DataError.Network> =
        authApi.register(RegisterRequestDto(email = email, password = password, name = name)).saveSession()

    private suspend fun Result<AuthResponseDto, DataError.Network>.saveSession(): EmptyResult<DataError.Network> =
        onSuccess { response -> sessionStorage.setAccessToken(response.accessToken) }.asEmptyResult()
}
