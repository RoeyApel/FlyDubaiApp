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
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.util.ObserveAsEvents
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchAction
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchEvent
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchState
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchViewModel

@Composable
fun SearchRoot(
    onNavigateToResults: (originCityId: Int, destinationCityId: Int, date: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is SearchEvent.NavigateToResults -> onNavigateToResults(event.originCityId, event.destinationCityId, event.date)
            SearchEvent.NavigateToHistory -> onNavigateToHistory()
            is SearchEvent.ShowError -> TODO("Show event.message in a snackbar")
        }
    }

    SearchScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
fun SearchScreen(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
) {
    // TODO: build the Search buses UI
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Search buses")
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    FlyDubaiTheme {
        SearchScreen(state = SearchState(), onAction = {})
    }
}
