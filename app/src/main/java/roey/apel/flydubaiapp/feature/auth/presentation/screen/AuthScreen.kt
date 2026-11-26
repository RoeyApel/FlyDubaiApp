package roey.apel.flydubaiapp.feature.auth.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.util.ObserveAsEvents
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.AuthAction
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.AuthEvent
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.AuthState
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.AuthViewModel

@Composable
fun AuthRoot(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            AuthEvent.AuthSuccess -> onAuthenticated()
            is AuthEvent.ShowError -> TODO("Show event.message in a snackbar")
        }
    }

    AuthScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun AuthScreen(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
) {
    // TODO: build the Sign in UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Sign in")
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenPreview() {
    FlyDubaiTheme {
        AuthScreen(state = AuthState(), onAction = {})
    }
}
