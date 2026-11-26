package roey.apel.flydubaiapp.feature.search.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.feature.search.presentation.model.RideUi

/** Result card: time range, bus name and type on the left, price and duration on the right. */
@Composable
fun RideCard(
    ride: RideUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // TODO: card layout from the results mockup
    Box(modifier = modifier.fillMaxWidth()) {
        Text(text = ride.busCompanyName)
    }
}
