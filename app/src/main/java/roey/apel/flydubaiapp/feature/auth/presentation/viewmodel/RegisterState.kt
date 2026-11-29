package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import androidx.compose.runtime.Stable
import roey.apel.flydubaiapp.core.presentation.util.UiText

/** Each error is shown only after the user has left that field. */
@Stable
data class RegisterState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val nameError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val canRegister: Boolean = false,
    val isRegistering: Boolean = false,
)
