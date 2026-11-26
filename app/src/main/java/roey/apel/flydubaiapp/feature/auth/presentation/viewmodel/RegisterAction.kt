package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

sealed interface RegisterAction {
    data class OnNameChange(val name: String) : RegisterAction
    data class OnEmailChange(val email: String) : RegisterAction
    data class OnPasswordChange(val password: String) : RegisterAction
    data object OnNameFocusLost : RegisterAction
    data object OnEmailFocusLost : RegisterAction
    data object OnPasswordFocusLost : RegisterAction
    data object OnTogglePasswordVisibility : RegisterAction
    data object OnRegisterClick : RegisterAction
    data object OnLoginClick : RegisterAction
}
