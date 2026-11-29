package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.core.domain.util.errorOrNull
import roey.apel.flydubaiapp.core.domain.util.onFailure
import roey.apel.flydubaiapp.feature.auth.domain.repository.AuthRepository
import roey.apel.flydubaiapp.feature.auth.domain.usecase.AuthInputValidator
import roey.apel.flydubaiapp.feature.auth.presentation.mapper.toLoginUiText
import roey.apel.flydubaiapp.feature.auth.presentation.mapper.toUiText

@KoinViewModel
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val authInputValidator: AuthInputValidator,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private var isEmailTouched = false

    // The password is deliberately not saved: SavedStateHandle data outlives the process.
    private val _state = MutableStateFlow(
        LoginState(email = savedStateHandle[EMAIL_KEY] ?: "").validated(),
    )
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>()
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.OnEmailChange -> {
                savedStateHandle[EMAIL_KEY] = action.email
                updateForm { it.copy(email = action.email) }
            }
            is LoginAction.OnPasswordChange -> updateForm { it.copy(password = action.password) }
            LoginAction.OnEmailFocusLost -> {
                isEmailTouched = true
                updateForm { it }
            }
            LoginAction.OnTogglePasswordVisibility -> _state.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }
            LoginAction.OnLoginClick -> login()
            LoginAction.OnRegisterClick -> viewModelScope.launch {
                _events.send(LoginEvent.NavigateToRegister)
            }
        }
    }

    private fun login() {
        val form = _state.value
        if (!form.canLogin || form.isLoggingIn) return

        viewModelScope.launch {
            _state.update { it.copy(isLoggingIn = true) }
            // On success the token is saved and AppNavGraph leaves the auth screens by itself.
            authRepository.login(email = form.email.trim(), password = form.password)
                .onFailure { error -> _events.send(LoginEvent.ShowError(error.toLoginUiText())) }
            _state.update { it.copy(isLoggingIn = false) }
        }
    }

    private fun updateForm(transform: (LoginState) -> LoginState) {
        _state.update { transform(it).validated() }
    }

    private fun LoginState.validated(): LoginState {
        val emailError = authInputValidator.validateEmail(email).errorOrNull()
        val passwordError = authInputValidator.validateLoginPassword(password).errorOrNull()
        return copy(
            emailError = emailError?.takeIf { isEmailTouched }?.toUiText(),
            canLogin = emailError == null && passwordError == null,
        )
    }

    private companion object {
        const val EMAIL_KEY = "email"
    }
}
