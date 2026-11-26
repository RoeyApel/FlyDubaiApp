package roey.apel.flydubaiapp.core.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme

/** The purple top area with title / subtitle used by the search, results and seat screens. */
@Composable
fun PurpleHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    // TODO: purple background, back/action icons, title + subtitle, city skyline art
    Box(modifier = modifier.fillMaxWidth()) {
        Text(text = title)
    }
}

@Preview(showBackground = true)
@Composable
private fun PurpleHeaderPreview() {
    FlyDubaiTheme {
        PurpleHeader(title = "Select your bus!", subtitle = "Pune  ->  Mumbai")
    }
}
