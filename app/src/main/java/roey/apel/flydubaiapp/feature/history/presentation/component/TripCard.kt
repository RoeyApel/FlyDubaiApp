package roey.apel.flydubaiapp.feature.history.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.feature.history.presentation.model.TripUi

@Composable
fun TripCard(
    trip: TripUi,
    modifier: Modifier = Modifier,
) {
    // TODO: card with route, date, bus, seat and amount paid
    Box(modifier = modifier.fillMaxWidth()) {
        Text(text = trip.route)
    }
}
