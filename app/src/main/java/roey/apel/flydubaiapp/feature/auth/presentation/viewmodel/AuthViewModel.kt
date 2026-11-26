package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.feature.auth.domain.repository.AuthRepository

@KoinViewModel
class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>()
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun onAction(action: AuthAction) {
        when (action) {
            is AuthAction.OnNameChange -> TODO("Handle OnNameChange")
            is AuthAction.OnEmailChange -> TODO("Handle OnEmailChange")
            is AuthAction.OnPasswordChange -> TODO("Handle OnPasswordChange")
            AuthAction.OnToggleModeClick -> TODO("Handle OnToggleModeClick")
            AuthAction.OnSubmitClick -> TODO("Handle OnSubmitClick")
        }
    }
}
