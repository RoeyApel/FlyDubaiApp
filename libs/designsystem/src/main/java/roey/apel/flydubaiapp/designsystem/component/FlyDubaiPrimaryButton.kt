package roey.apel.flydubaiapp.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Full-width purple action button ("Search Buses", "Buy", "Pay", "Back to home"). */
@Composable
fun FlyDubaiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (isLoading) CircularProgressIndicator() else Text(text = text)
    }
}

@Preview
@Composable
private fun FlyDubaiPrimaryButtonPreview() {
    FlyDubaiPrimaryButton(text = "Search Buses", onClick = {})
}
