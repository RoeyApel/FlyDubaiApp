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
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationAction
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationEvent
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationState
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationViewModel

@Composable
fun ConfirmationRoot(
    route: BookingRoute.Confirmation,
    onBackToHome: () -> Unit,
    viewModel: ConfirmationViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ConfirmationEvent.NavigateToHome -> onBackToHome()
        }
    }

    ConfirmationScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun ConfirmationScreen(
    state: ConfirmationState,
    onAction: (ConfirmationAction) -> Unit,
) {
    // TODO: build the Ticket payment successful UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Ticket payment successful")
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationScreenPreview() {
    FlyDubaiTheme {
        ConfirmationScreen(state = ConfirmationState(), onAction = {})
    }
}
