package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

sealed interface AuthAction {
    data class OnNameChange(val name: String) : AuthAction
    data class OnEmailChange(val email: String) : AuthAction
    data class OnPasswordChange(val password: String) : AuthAction
    data object OnToggleModeClick : AuthAction
    data object OnSubmitClick : AuthAction
}
