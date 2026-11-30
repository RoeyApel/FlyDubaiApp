package roey.apel.flydubaiapp.feature.booking.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors
import roey.apel.flydubaiapp.feature.booking.presentation.model.RideSummaryUi

/** The selected trip: time range, bus company and type on the left, price and duration on the right. */
@Composable
fun RideSummaryCard(
    ride: RideSummaryUi,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = ride.formattedTimeRange,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(text = ride.busCompanyName, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = ride.busTypeLabel.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = ride.formattedPrice,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FlyDubaiColors.Orange,
                )
                Text(
                    text = ride.formattedDuration,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RideSummaryCardPreview() {
    FlyDubaiTheme {
        RideSummaryCard(
            ride = RideSummaryUi(
                originCityName = "Tel Aviv",
                destinationCityName = "Jerusalem",
                formattedDate = "Nov 30, 2026",
                formattedTimeRange = "5:00 AM - 6:00 AM",
                busCompanyName = "Egged",
                busTypeLabel = UiText.DynamicString("A/C Sleeper (2+2)"),
                formattedPrice = "$33.50",
                formattedDuration = "1h",
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
