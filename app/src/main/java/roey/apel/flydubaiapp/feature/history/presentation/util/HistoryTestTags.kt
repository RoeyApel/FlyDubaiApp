package roey.apel.flydubaiapp.feature.history.presentation.util

import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.designsystem.modifier.testTag

// same thing
/** Test tags for the trip history screen. */
object HistoryTestTags {
    const val PREFIX = "history"
    const val BACK_BUTTON = "back_button"
    const val LIST = "list"
    const val LOADING = "loading"
    const val EMPTY = "empty"
    fun trip(id: Int) = "trip_$id"
}

fun Modifier.historyTag(tag: String?): Modifier = testTag(HistoryTestTags.PREFIX, tag)
