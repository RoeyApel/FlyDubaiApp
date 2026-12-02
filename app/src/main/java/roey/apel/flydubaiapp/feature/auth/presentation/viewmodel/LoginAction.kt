package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

// Action Event, State interfaces/classes belong in model or directly in the viewmodel file
sealed interface LoginAction {
    data class OnEmailChange(val email: String) : LoginAction
    data class OnPasswordChange(val password: String) : LoginAction
    data object OnEmailFocusLost : LoginAction
    data object OnTogglePasswordVisibility : LoginAction
    data object OnLoginClick : LoginAction
}
