package roey.apel.flydubaiapp.feature.search.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors

/** Stand-in for the bus artwork in the mockup, drawn from a vector so it needs no image asset. */
@Composable
fun BusIllustration(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_bus),
        contentDescription = null,
        tint = FlyDubaiColors.Orange,
        modifier = modifier
            .size(72.dp)
            .background(color = Color.White.copy(alpha = 0.15f), shape = CircleShape)
            .padding(16.dp),
    )
}

@Preview
@Composable
private fun BusIllustrationPreview() {
    FlyDubaiTheme {
        BusIllustration()
    }
}
