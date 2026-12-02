package roey.apel.flydubaiapp.core.presentation.mapper

import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.core.domain.util.DataError

fun DataError.toUiText(): UiText {
    val resId = when (this) {
        DataError.Network.NO_INTERNET -> R.string.error_no_internet
        DataError.Network.REQUEST_TIMEOUT -> R.string.error_request_timeout
        DataError.Network.UNAUTHORIZED -> R.string.error_unauthorized
        DataError.Network.CONFLICT -> R.string.error_conflict // notice that this error message is hardcoded to your app's use, instead of a general conflict error.
        DataError.Network.SERVER_ERROR,
        DataError.Network.SERVICE_UNAVAILABLE -> R.string.error_server
        DataError.Local.DISK_FULL -> R.string.error_disk_full
        else -> R.string.error_unknown
    }
    return UiText.StringResource(resId)
}
