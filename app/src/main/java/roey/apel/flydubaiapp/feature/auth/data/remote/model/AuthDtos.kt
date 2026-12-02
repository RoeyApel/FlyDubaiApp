package roey.apel.flydubaiapp.feature.auth.data.remote.model

import kotlinx.serialization.Serializable

// be consistent with your code style - here you combined all the dto declarations into a single file
// in the core you put each data class in a separate file.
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
