package roey.apel.flydubaiapp.feature.booking.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi

/** Seat grid with an aisle between columns B and C, plus the Booked / Available / Your Seat legend. */
@Composable
fun SeatMapGrid(
    seats: List<List<SeatUi>>,
    onSeatClick: (Seat) -> Unit,
    modifier: Modifier = Modifier,
) {
    // TODO: grid layout from the seat-selection mockup
    Box(modifier = modifier) {
        Text(text = "Seat map")
    }
}
