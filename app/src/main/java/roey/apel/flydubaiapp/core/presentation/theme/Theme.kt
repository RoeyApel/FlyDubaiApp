package roey.apel.flydubaiapp.core.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiTypography

private val LightColorScheme = lightColorScheme(
    primary = FlyDubaiColors.Purple,
    secondary = FlyDubaiColors.Orange,
    tertiary = FlyDubaiColors.PurpleLight,
)

@Composable
fun FlyDubaiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = FlyDubaiTypography,
        content = content,
    )
}
