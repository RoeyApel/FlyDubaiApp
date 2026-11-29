package roey.apel.flydubaiapp.feature.auth.data.remote.api

import io.ktor.client.HttpClient
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.data.remote.api.post
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.auth.data.remote.model.AuthResponseDto
import roey.apel.flydubaiapp.feature.auth.data.remote.model.LoginRequestDto
import roey.apel.flydubaiapp.feature.auth.data.remote.model.RegisterRequestDto

@Single
class AuthApi(
    private val httpClient: HttpClient,
) {
    suspend fun login(request: LoginRequestDto): Result<AuthResponseDto, DataError.Network> =
        httpClient.post(route = "/auth/login", body = request)

    suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto, DataError.Network> =
        httpClient.post(route = "/auth/register", body = request)
}
