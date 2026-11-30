package roey.apel.flydubaiapp.feature.history.presentation.component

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors
import roey.apel.flydubaiapp.feature.history.presentation.model.TripUi

/** One purchased trip: route, date, time range, bus and seat on the left, amount paid on the right. */
@Composable
fun TripCard(
    trip: TripUi,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = trip.route,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(text = trip.formattedDate, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = trip.formattedTimeRange,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = trip.formattedAmountPaid,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FlyDubaiColors.Orange,
                )
            }
            Text(
                text = stringResource(R.string.history_bus_and_seat, trip.busCompanyName, trip.seatLabel),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.history_transaction, trip.transactionNumber),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TripCardPreview() {
    FlyDubaiTheme {
        TripCard(
            trip = TripUi(
                id = 1,
                route = "Tel Aviv → Jerusalem",
                formattedDate = "Nov 30, 2026",
                formattedTimeRange = "5:00 AM - 6:00 AM",
                busCompanyName = "Egged",
                seatLabel = "5C",
                formattedAmountPaid = "$33.50",
                transactionNumber = "TXN-8F3K2Q9D",
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
