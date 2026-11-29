package roey.apel.flydubaiapp.feature.auth.presentation.mapper

import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.feature.auth.domain.usecase.AuthInputError
import roey.apel.flydubaiapp.feature.auth.domain.usecase.AuthInputValidator
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText

fun AuthInputError.toUiText(): UiText = when (this) {
    AuthInputError.INVALID_EMAIL -> UiText.StringResource(R.string.auth_error_invalid_email)
    AuthInputError.PASSWORD_REQUIRED -> UiText.StringResource(R.string.auth_error_password_required)
    AuthInputError.PASSWORD_TOO_SHORT -> UiText.StringResource(
        R.string.auth_error_password_too_short,
        arrayOf<Any>(AuthInputValidator.PASSWORD_MIN_LENGTH),
    )
    AuthInputError.PASSWORD_TOO_LONG -> UiText.StringResource(
        R.string.auth_error_password_too_long,
        arrayOf<Any>(AuthInputValidator.PASSWORD_MAX_LENGTH),
    )
    AuthInputError.NAME_REQUIRED -> UiText.StringResource(R.string.auth_error_name_required)
}

/** On sign-in, 401 means a wrong email or password, not an expired session. */
fun DataError.Network.toLoginUiText(): UiText = when (this) {
    DataError.Network.UNAUTHORIZED -> UiText.StringResource(R.string.auth_error_invalid_credentials)
    DataError.Network.BAD_REQUEST -> UiText.StringResource(R.string.auth_error_check_details)
    else -> toUiText()
}

/** On sign-up, 409 means the email is already registered. */
fun DataError.Network.toRegisterUiText(): UiText = when (this) {
    DataError.Network.CONFLICT -> UiText.StringResource(R.string.auth_error_email_taken)
    DataError.Network.BAD_REQUEST -> UiText.StringResource(R.string.auth_error_check_details)
    else -> toUiText()
}
