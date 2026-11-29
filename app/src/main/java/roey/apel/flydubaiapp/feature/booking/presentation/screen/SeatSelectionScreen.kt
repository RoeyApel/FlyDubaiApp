package roey.apel.flydubaiapp.feature.booking.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.SeatSelectionAction
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.SeatSelectionEvent
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.SeatSelectionState
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.SeatSelectionViewModel

@Composable
fun SeatSelectionRoot(
    route: BookingRoute.SeatSelection,
    onNavigateToPayment: (rideId: Int, seatRow: Int, seatColumn: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: SeatSelectionViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is SeatSelectionEvent.NavigateToPayment -> onNavigateToPayment(event.rideId, event.seatRow, event.seatColumn)
            SeatSelectionEvent.NavigateBack -> onBack()
            is SeatSelectionEvent.ShowError -> TODO("Show event.message in a snackbar")
        }
    }

    SeatSelectionScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun SeatSelectionScreen(
    state: SeatSelectionState,
    onAction: (SeatSelectionAction) -> Unit,
) {
    // TODO: build the Select your seat UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Select your seat")
    }
}

@Preview(showBackground = true)
@Composable
private fun SeatSelectionScreenPreview() {
    FlyDubaiTheme {
        SeatSelectionScreen(state = SeatSelectionState(), onAction = {})
    }
}
