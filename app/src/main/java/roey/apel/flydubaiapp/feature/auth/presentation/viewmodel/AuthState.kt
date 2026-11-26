package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

data class AuthState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
)
