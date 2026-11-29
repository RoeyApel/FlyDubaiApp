package roey.apel.flydubaiapp.feature.history.presentation.screen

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
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryAction
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryEvent
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryState
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryViewModel

@Composable
fun HistoryRoot(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            HistoryEvent.NavigateBack -> onBack()
        }
    }

    HistoryScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryState,
    onAction: (HistoryAction) -> Unit,
) {
    // TODO: build the My trips UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "My trips")
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    FlyDubaiTheme {
        HistoryScreen(state = HistoryState(), onAction = {})
    }
}
