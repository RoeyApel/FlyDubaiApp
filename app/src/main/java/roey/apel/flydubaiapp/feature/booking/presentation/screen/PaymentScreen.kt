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
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentAction
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentEvent
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentState
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentViewModel

@Composable
fun PaymentRoot(
    route: BookingRoute.Payment,
    onNavigateToConfirmation: (bookingId: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is PaymentEvent.NavigateToConfirmation -> onNavigateToConfirmation(event.bookingId)
            PaymentEvent.NavigateBack -> onBack()
            is PaymentEvent.ShowError -> TODO("Show event.message in a snackbar")
        }
    }

    PaymentScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun PaymentScreen(
    state: PaymentState,
    onAction: (PaymentAction) -> Unit,
) {
    // TODO: build the Payment UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Payment")
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenPreview() {
    FlyDubaiTheme {
        PaymentScreen(state = PaymentState(), onAction = {})
    }
}
