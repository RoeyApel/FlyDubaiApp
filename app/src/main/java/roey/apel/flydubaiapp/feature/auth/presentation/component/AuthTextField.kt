package roey.apel.flydubaiapp.feature.auth.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme

/**
 * Outlined text field for the auth forms. Shows [error] under the field, or [supportingText]
 * when there is no error. [onFocusLost] fires once the user has been in the field and leaves it,
 * so the screen can wait until then before showing an error.
 */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    autofillType: ContentType,
    modifier: Modifier = Modifier,
    error: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    onFocusLost: () -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    // UI-only focus bookkeeping: the first unfocused callback fires before the user ever touched the field.
    var hasBeenFocused by remember { mutableStateOf(false) }
    val bottomText = error ?: supportingText

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        isError = error != null,
        supportingText = bottomText?.let { { Text(text = it) } },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentType = autofillType }
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    hasBeenFocused = true
                } else if (hasBeenFocused) {
                    onFocusLost()
                }
            },
    )
}

/** [AuthTextField] for passwords, with a Show / Hide button. */
@Composable
fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPasswordVisible: Boolean,
    onToggleVisibility: () -> Unit,
    autofillType: ContentType,
    modifier: Modifier = Modifier,
    toggleModifier: Modifier = Modifier,
    error: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    onFocusLost: () -> Unit = {},
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    AuthTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        autofillType = autofillType,
        modifier = modifier,
        error = error,
        supportingText = supportingText,
        enabled = enabled,
        onFocusLost = onFocusLost,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
            autoCorrectEnabled = false,
        ),
        keyboardActions = keyboardActions,
        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = onToggleVisibility, enabled = enabled, modifier = toggleModifier) {
                Text(
                    text = stringResource(
                        if (isPasswordVisible) R.string.auth_hide_password else R.string.auth_show_password,
                    ),
                )
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AuthTextFieldPreview() {
    FlyDubaiTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AuthTextField(
                value = "roey@",
                onValueChange = {},
                label = "Email",
                autofillType = ContentType.EmailAddress,
                error = "Enter a valid email address",
            )
            PasswordTextField(
                value = "secret123",
                onValueChange = {},
                label = "Password",
                isPasswordVisible = false,
                onToggleVisibility = {},
                autofillType = ContentType.Password,
                supportingText = "At least 8 characters",
            )
        }
    }
}
