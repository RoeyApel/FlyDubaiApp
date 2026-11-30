package roey.apel.flydubaiapp.feature.history.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.component.PurpleHeader
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.feature.history.presentation.component.TripCard
import roey.apel.flydubaiapp.feature.history.presentation.model.TripUi
import roey.apel.flydubaiapp.feature.history.presentation.util.HistoryTestTags
import roey.apel.flydubaiapp.feature.history.presentation.util.historyTag
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryState
import roey.apel.flydubaiapp.feature.history.presentation.viewmodel.HistoryViewModel

@Composable
fun HistoryRoot(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HistoryScreen(
        state = state,
        onBackClick = onBack,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryState,
    onBackClick: () -> Unit,
) {
    Scaffold(
        // The header draws behind the status bar and pads itself.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PurpleHeader(
                title = stringResource(R.string.history_title),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.historyTag(HistoryTestTags.BACK_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .historyTag(HistoryTestTags.LOADING),
                    )
                    state.isEmpty -> Text(
                        text = stringResource(R.string.history_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                            .historyTag(HistoryTestTags.EMPTY),
                    )
                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .historyTag(HistoryTestTags.LIST),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(items = state.trips, key = { it.id }) { trip ->
                            TripCard(
                                trip = trip,
                                modifier = Modifier.historyTag(HistoryTestTags.trip(trip.id)),
                            )
                        }
                        item { Box(modifier = Modifier.navigationBarsPadding()) }
                    }
                }
            }
        }
    }
}

private val PreviewTrips = listOf(
    TripUi(1, "Tel Aviv → Jerusalem", "Nov 30, 2026", "5:00 AM - 6:00 AM", "Egged", "5C", "$33.50", "TXN-8F3K2Q9D"),
    TripUi(2, "Haifa → Eilat", "Dec 3, 2026", "8:00 AM - 3:00 PM", "Dan", "2A", "$61.00", "TXN-7H2M4P8Q"),
)

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    FlyDubaiTheme {
        HistoryScreen(state = HistoryState(trips = PreviewTrips), onBackClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenEmptyPreview() {
    FlyDubaiTheme {
        HistoryScreen(state = HistoryState(), onBackClick = {})
    }
}
