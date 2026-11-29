package roey.apel.flydubaiapp.feature.auth.presentation.util

import roey.apel.flydubaiapp.core.util.EmptyResult
import roey.apel.flydubaiapp.core.util.Error
import roey.apel.flydubaiapp.core.util.Result

// TODO: I would treat a validator as a usecase - move to domain and make it a singleton class.
// this is handling business logic so this does not belong inside presentation

enum class AuthInputError : Error {
    INVALID_EMAIL,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    NAME_REQUIRED,
}

/** Client-side checks for quick feedback. The limits match the backend's RegisterDto, which validates again. */
object AuthInputValidator {
    const val PASSWORD_MIN_LENGTH = 8
    const val PASSWORD_MAX_LENGTH = 128

    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateEmail(email: String): EmptyResult<AuthInputError> =
        validIf(EMAIL_REGEX.matches(email.trim())) { AuthInputError.INVALID_EMAIL }

    /** Sign-in only needs a password; its length rules apply when the account is created. */
    fun validateLoginPassword(password: String): EmptyResult<AuthInputError> =
        validIf(password.isNotEmpty()) { AuthInputError.PASSWORD_REQUIRED }

    fun validateNewPassword(password: String): EmptyResult<AuthInputError> = when {
        password.length < PASSWORD_MIN_LENGTH -> Result.Error(AuthInputError.PASSWORD_TOO_SHORT)
        password.length > PASSWORD_MAX_LENGTH -> Result.Error(AuthInputError.PASSWORD_TOO_LONG)
        else -> Result.Success(Unit)
    }

    fun validateName(name: String): EmptyResult<AuthInputError> =
        validIf(name.isNotBlank()) { AuthInputError.NAME_REQUIRED }

    private inline fun validIf(isValid: Boolean, error: () -> AuthInputError): EmptyResult<AuthInputError> =
        if (isValid) Result.Success(Unit) else Result.Error(error())
}
