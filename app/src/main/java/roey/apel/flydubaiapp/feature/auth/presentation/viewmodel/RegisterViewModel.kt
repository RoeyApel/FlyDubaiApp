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
import roey.apel.flydubaiapp.feature.auth.presentation.mapper.toRegisterUiText
import roey.apel.flydubaiapp.feature.auth.presentation.mapper.toUiText

@KoinViewModel
class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val authInputValidator: AuthInputValidator,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val touchedFields = mutableSetOf<Field>()

    // The password is deliberately not saved: SavedStateHandle data outlives the process.
    private val _state = MutableStateFlow(
        RegisterState(
            name = savedStateHandle[NAME_KEY] ?: "",
            email = savedStateHandle[EMAIL_KEY] ?: "",
        ).validated(),
    )
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>()
    val events: Flow<RegisterEvent> = _events.receiveAsFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.OnNameChange -> {
                savedStateHandle[NAME_KEY] = action.name
                updateForm { it.copy(name = action.name) }
            }
            is RegisterAction.OnEmailChange -> {
                savedStateHandle[EMAIL_KEY] = action.email
                updateForm { it.copy(email = action.email) }
            }
            is RegisterAction.OnPasswordChange -> updateForm { it.copy(password = action.password) }
            RegisterAction.OnNameFocusLost -> markTouched(Field.NAME)
            RegisterAction.OnEmailFocusLost -> markTouched(Field.EMAIL)
            RegisterAction.OnPasswordFocusLost -> markTouched(Field.PASSWORD)
            RegisterAction.OnTogglePasswordVisibility -> _state.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }
            RegisterAction.OnRegisterClick -> register()
            RegisterAction.OnLoginClick -> viewModelScope.launch {
                _events.send(RegisterEvent.NavigateToLogin)
            }
        }
    }

    private fun register() {
        val form = _state.value
        if (!form.canRegister || form.isRegistering) return

        viewModelScope.launch {
            _state.update { it.copy(isRegistering = true) }
            // On success the token is saved and AppNavGraph leaves the auth screens by itself.
            authRepository.register(
                name = form.name.trim(),
                email = form.email.trim(),
                password = form.password,
            )
                .onFailure { error -> _events.send(RegisterEvent.ShowError(error.toRegisterUiText())) }
            _state.update { it.copy(isRegistering = false) }
        }
    }

    private fun markTouched(field: Field) {
        touchedFields += field
        updateForm { it }
    }

    private fun updateForm(transform: (RegisterState) -> RegisterState) {
        _state.update { transform(it).validated() }
    }

    private fun RegisterState.validated(): RegisterState {
        val nameError = authInputValidator.validateName(name).errorOrNull()
        val emailError = authInputValidator.validateEmail(email).errorOrNull()
        val passwordError = authInputValidator.validateNewPassword(password).errorOrNull()
        return copy(
            nameError = nameError?.takeIf { Field.NAME in touchedFields }?.toUiText(),
            emailError = emailError?.takeIf { Field.EMAIL in touchedFields }?.toUiText(),
            passwordError = passwordError?.takeIf { Field.PASSWORD in touchedFields }?.toUiText(),
            canRegister = nameError == null && emailError == null && passwordError == null,
        )
    }

    private enum class Field { NAME, EMAIL, PASSWORD }

    private companion object {
        const val NAME_KEY = "name"
        const val EMAIL_KEY = "email"
    }
}
