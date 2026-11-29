package roey.apel.flydubaiapp.feature.search.presentation.util

import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.designsystem.modifier.testTag

/** Test tags for the Results screen. */
object ResultsTestTags {
    const val PREFIX = "results"
    const val BACK_BUTTON = "back_button"
    const val LIST = "list"
    const val LOADING = "loading"
    const val EMPTY = "empty"
    const val ERROR = "error"
    const val RETRY_BUTTON = "retry_button"
    fun ride(id: Int) = "ride_$id"
}

fun Modifier.resultsTag(tag: String?): Modifier = testTag(ResultsTestTags.PREFIX, tag)
