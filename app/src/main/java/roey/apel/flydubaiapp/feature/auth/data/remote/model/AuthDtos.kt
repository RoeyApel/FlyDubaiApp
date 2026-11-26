package roey.apel.flydubaiapp.feature.auth.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    val name: String,
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val user: UserDto,
)

@Serializable
data class UserDto(
    val id: Int,
    val email: String,
    val name: String,
)
