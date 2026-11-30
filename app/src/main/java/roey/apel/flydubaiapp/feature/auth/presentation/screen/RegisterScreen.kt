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
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import roey.apel.flydubaiapp.feature.auth.domain.usecase.AuthInputValidator
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.RegisterAction
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.RegisterEvent
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.RegisterState
import roey.apel.flydubaiapp.feature.auth.presentation.viewmodel.RegisterViewModel

@Composable
fun RegisterRoot(
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is RegisterEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    RegisterScreen(
        state = state,
        onAction = viewModel::onAction,
        onLoginClick = onNavigateToLogin,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun RegisterScreen(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    onLoginClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onAction(RegisterAction.OnRegisterClick)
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
                title = stringResource(R.string.register_title),
                subtitle = stringResource(R.string.register_subtitle),
            )
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuthTextField(
                    value = state.name,
                    onValueChange = { onAction(RegisterAction.OnNameChange(it)) },
                    label = stringResource(R.string.auth_name_label),
                    autofillType = ContentType.PersonFullName,
                    error = state.nameError?.asString(),
                    enabled = !state.isRegistering,
                    onFocusLost = { onAction(RegisterAction.OnNameFocusLost) },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.tag(RegisterTestTags.NAME_FIELD),
                )
                AuthTextField(
                    value = state.email,
                    onValueChange = { onAction(RegisterAction.OnEmailChange(it)) },
                    label = stringResource(R.string.auth_email_label),
                    autofillType = ContentType.EmailAddress + ContentType.NewUsername,
                    error = state.emailError?.asString(),
                    enabled = !state.isRegistering,
                    onFocusLost = { onAction(RegisterAction.OnEmailFocusLost) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        autoCorrectEnabled = false,
                    ),
                    modifier = Modifier.tag(RegisterTestTags.EMAIL_FIELD),
                )
                PasswordTextField(
                    value = state.password,
                    onValueChange = { onAction(RegisterAction.OnPasswordChange(it)) },
                    label = stringResource(R.string.auth_password_label),
                    isPasswordVisible = state.isPasswordVisible,
                    onToggleVisibility = { onAction(RegisterAction.OnTogglePasswordVisibility) },
                    autofillType = ContentType.NewPassword,
                    error = state.passwordError?.asString(),
                    supportingText = stringResource(
                        R.string.auth_password_hint,
                        AuthInputValidator.PASSWORD_MIN_LENGTH,
                    ),
                    enabled = !state.isRegistering,
                    onFocusLost = { onAction(RegisterAction.OnPasswordFocusLost) },
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.tag(RegisterTestTags.PASSWORD_FIELD),
                    toggleModifier = Modifier.tag(RegisterTestTags.PASSWORD_VISIBILITY_TOGGLE),
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlyDubaiPrimaryButton(
                    text = stringResource(R.string.register_button),
                    onClick = submit,
                    enabled = state.canRegister,
                    isLoading = state.isRegistering,
                    modifier = Modifier.tag(RegisterTestTags.REGISTER_BUTTON),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.register_have_account),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    TextButton(
                        onClick = onLoginClick,
                        enabled = !state.isRegistering,
                        modifier = Modifier.tag(RegisterTestTags.LOGIN_BUTTON),
                    ) {
                        Text(text = stringResource(R.string.register_sign_in))
                    }
                }
            }
        }
    }
}

object RegisterTestTags {
    const val PREFIX = "register"
    const val NAME_FIELD = "name_field"
    const val EMAIL_FIELD = "email_field"
    const val PASSWORD_FIELD = "password_field"
    const val PASSWORD_VISIBILITY_TOGGLE = "password_visibility_toggle"
    const val REGISTER_BUTTON = "register_button"
    const val LOGIN_BUTTON = "login_button"
}

private fun Modifier.tag(tag: String?): Modifier = testTag(RegisterTestTags.PREFIX, tag)

@Preview
@Composable
private fun RegisterScreenPreview() {
    FlyDubaiTheme {
        RegisterScreen(
            state = RegisterState(
                name = "Roey Apel",
                email = "roey@example.com",
                password = "secret123",
                canRegister = true,
            ),
            onAction = {},
            onLoginClick = {},
        )
    }
}

@Preview
@Composable
private fun RegisterScreenErrorPreview() {
    FlyDubaiTheme {
        RegisterScreen(
            state = RegisterState(
                name = "",
                email = "roey@",
                password = "123",
                nameError = UiText.DynamicString("Enter your name"),
                emailError = UiText.DynamicString("Enter a valid email address"),
                passwordError = UiText.DynamicString("Password must be at least 8 characters"),
            ),
            onAction = {},
            onLoginClick = {},
        )
    }
}
