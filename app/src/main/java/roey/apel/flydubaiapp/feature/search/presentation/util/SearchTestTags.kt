package roey.apel.flydubaiapp.feature.search.presentation.util

import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.designsystem.modifier.testTag

/** Test tags for the Search screen and the components it is built from. */
object SearchTestTags {
    const val PREFIX = "search"
    const val ORIGIN_FIELD = "origin_field"
    const val DESTINATION_FIELD = "destination_field"
    const val DATE_FIELD = "date_field"
    const val SWAP_BUTTON = "swap_button"
    const val SEARCH_BUTTON = "search_button"
    const val HISTORY_BUTTON = "history_button"
    const val LOGOUT_BUTTON = "logout_button"
    const val LOGOUT_DIALOG = "logout_dialog"
    const val LOGOUT_CONFIRM_BUTTON = "logout_confirm_button"
    const val LOGOUT_CANCEL_BUTTON = "logout_cancel_button"
    const val RETRY_BUTTON = "retry_button"
    const val CITIES_LOADING = "cities_loading"
    const val CITIES_ERROR = "cities_error"
}

fun Modifier.searchTag(tag: String?): Modifier = testTag(SearchTestTags.PREFIX, tag)
