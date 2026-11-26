package roey.apel.flydubaiapp.feature.search.presentation.screen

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
import roey.apel.flydubaiapp.core.util.ObserveAsEvents
import roey.apel.flydubaiapp.feature.search.presentation.navigation.SearchRoute
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.ResultsAction
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.ResultsEvent
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.ResultsState
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.ResultsViewModel

@Composable
fun ResultsRoot(
    route: SearchRoute.Results,
    onNavigateToSeatSelection: (rideId: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: ResultsViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ResultsEvent.NavigateToSeatSelection -> onNavigateToSeatSelection(event.rideId)
            ResultsEvent.NavigateBack -> onBack()
            is ResultsEvent.ShowError -> TODO("Show event.message in a snackbar")
        }
    }

    ResultsScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun ResultsScreen(
    state: ResultsState,
    onAction: (ResultsAction) -> Unit,
) {
    // TODO: build the Search results UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Search results")
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    FlyDubaiTheme {
        ResultsScreen(state = ResultsState(), onAction = {})
    }
}
