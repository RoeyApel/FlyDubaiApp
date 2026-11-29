package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import androidx.compose.runtime.Stable
import roey.apel.flydubaiapp.core.presentation.util.UiText

@Stable
data class LoginState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    /** Shown only after the user has left the email field. */
    val emailError: UiText? = null,
    val canLogin: Boolean = false,
    val isLoggingIn: Boolean = false,
)
