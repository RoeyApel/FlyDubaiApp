package roey.apel.flydubaiapp.feature.auth.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.designsystem.component.FlyDubaiPrimaryButton
import roey.apel.flydubaiapp.designsystem.modifier.testTag
import roey.apel.flydubaiapp.feature.auth.presentation.component.AuthHeader
import roey.apel.flydubaiapp.feature.auth.presentation.component.AuthTextField
import roey.apel.flydubaiapp.feature.auth.presentation.component.PasswordTextField
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.LoginAction
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.LoginEvent
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.LoginState
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.LoginViewModel

@Composable
fun LoginRoot(
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is LoginEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    LoginScreen(
        state = state,
        onAction = viewModel::onAction,
        onRegisterClick = onNavigateToRegister,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun LoginScreen(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    onRegisterClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onAction(LoginAction.OnLoginClick)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        // The header draws behind the status bar and pads itself.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            AuthHeader(
                title = stringResource(R.string.login_title),
                subtitle = stringResource(R.string.login_subtitle),
            )
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuthTextField(
                    value = state.email,
                    onValueChange = { onAction(LoginAction.OnEmailChange(it)) },
                    label = stringResource(R.string.auth_email_label),
                    autofillType = ContentType.EmailAddress + ContentType.Username,
                    error = state.emailError?.asString(),
                    enabled = !state.isLoggingIn,
                    onFocusLost = { onAction(LoginAction.OnEmailFocusLost) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        autoCorrectEnabled = false,
                    ),
                    modifier = Modifier.tag(LoginTestTags.EMAIL_FIELD),
                )
                PasswordTextField(
                    value = state.password,
                    onValueChange = { onAction(LoginAction.OnPasswordChange(it)) },
                    label = stringResource(R.string.auth_password_label),
                    isPasswordVisible = state.isPasswordVisible,
                    onToggleVisibility = { onAction(LoginAction.OnTogglePasswordVisibility) },
                    autofillType = ContentType.Password,
                    enabled = !state.isLoggingIn,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.tag(LoginTestTags.PASSWORD_FIELD),
                    toggleModifier = Modifier.tag(LoginTestTags.PASSWORD_VISIBILITY_TOGGLE),
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlyDubaiPrimaryButton(
                    text = stringResource(R.string.login_button),
                    onClick = submit,
                    enabled = state.canLogin,
                    isLoading = state.isLoggingIn,
                    modifier = Modifier.tag(LoginTestTags.LOGIN_BUTTON),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.login_no_account),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    TextButton(
                        onClick = onRegisterClick,
                        enabled = !state.isLoggingIn,
                        modifier = Modifier.tag(LoginTestTags.REGISTER_BUTTON),
                    ) {
                        Text(text = stringResource(R.string.login_create_account))
                    }
                }
            }
        }
    }
}

object LoginTestTags {
    const val PREFIX = "login"
    const val EMAIL_FIELD = "email_field"
    const val PASSWORD_FIELD = "password_field"
    const val PASSWORD_VISIBILITY_TOGGLE = "password_visibility_toggle"
    const val LOGIN_BUTTON = "login_button"
    const val REGISTER_BUTTON = "register_button"
}

private fun Modifier.tag(tag: String?): Modifier = testTag(LoginTestTags.PREFIX, tag)

@Preview
@Composable
private fun LoginScreenPreview() {
    FlyDubaiTheme {
        LoginScreen(
            state = LoginState(email = "roey@example.com", password = "secret123", canLogin = true),
            onAction = {},
            onRegisterClick = {},
        )
    }
}

@Preview
@Composable
private fun LoginScreenErrorPreview() {
    FlyDubaiTheme {
        LoginScreen(
            state = LoginState(
                email = "roey@",
                emailError = UiText.DynamicString("Enter a valid email address"),
            ),
            onAction = {},
            onRegisterClick = {},
        )
    }
}
