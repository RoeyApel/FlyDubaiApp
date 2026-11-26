package roey.apel.flydubaiapp.designsystem.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/** Builds the same tag string in production code and in tests, e.g. "login_email_field". */
fun buildTestTag(prefix: String, tag: String): String = "${prefix}_$tag"

/** Applies a screen-prefixed test tag. Does nothing when [tag] is null. */
fun Modifier.testTag(prefix: String, tag: String?): Modifier =
    if (tag == null) this else this.testTag(buildTestTag(prefix, tag))
