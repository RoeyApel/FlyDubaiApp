package roey.apel.flydubaiapp.feature.search.presentation.screen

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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.component.PurpleHeader
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.feature.search.presentation.util.ResultsTestTags
import roey.apel.flydubaiapp.feature.search.presentation.util.resultsTag
import roey.apel.flydubaiapp.core.presentation.component.MessageWithRetry
import roey.apel.flydubaiapp.feature.search.presentation.component.RideCard
import roey.apel.flydubaiapp.feature.search.presentation.model.RideUi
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
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ResultsEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    ResultsScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        onRideClick = onNavigateToSeatSelection,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun ResultsScreen(
    state: ResultsState,
    onAction: (ResultsAction) -> Unit,
    onBackClick: () -> Unit,
    onRideClick: (rideId: Int) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        // The header draws behind the status bar and pads itself.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PurpleHeader(
                title = stringResource(R.string.results_title),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.resultsTag(ResultsTestTags.BACK_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.results_back),
                        )
                    }
                },
            ) {
                if (state.originCityName.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.results_route,
                            state.originCityName,
                            state.destinationCityName,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Text(
                    text = state.formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .resultsTag(ResultsTestTags.LOADING),
                    )
                    state.hasLoadFailed -> MessageWithRetry(
                        message = stringResource(R.string.results_failed),
                        retryLabel = stringResource(R.string.results_retry),
                        onRetry = { onAction(ResultsAction.OnRetryClick) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .resultsTag(ResultsTestTags.ERROR),
                        retryButtonModifier = Modifier.resultsTag(ResultsTestTags.RETRY_BUTTON),
                    )
                    state.isEmpty -> Text(
                        text = stringResource(R.string.results_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                            .resultsTag(ResultsTestTags.EMPTY),
                    )
                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .resultsTag(ResultsTestTags.LIST),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(items = state.rides, key = { it.id }) { ride ->
                            RideCard(
                                ride = ride,
                                onClick = { onRideClick(ride.id) },
                                modifier = Modifier.resultsTag(ResultsTestTags.ride(ride.id)),
                            )
                        }
                        item { Box(modifier = Modifier.navigationBarsPadding()) }
                    }
                }
            }
        }
    }
}

private val PreviewRides = listOf(
    RideUi(1, "9:00 AM - 12:30 PM", "3h 30m", "$600.00", "Expo bus service", UiText.DynamicString("A/C Sleeper (2+2)")),
    RideUi(2, "10:00 AM - 2:00 PM", "4h", "$560.00", "Red Bus service", UiText.DynamicString("A/C Sleeper (2+2)")),
)

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    FlyDubaiTheme {
        ResultsScreen(
            state = ResultsState(
                originCityName = "Pune",
                destinationCityName = "Mumbai",
                formattedDate = "Thursday, December 3, 2026",
                rides = PreviewRides,
            ),
            onAction = {},
            onBackClick = {},
            onRideClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenEmptyPreview() {
    FlyDubaiTheme {
        ResultsScreen(
            state = ResultsState(
                originCityName = "Pune",
                destinationCityName = "Mumbai",
                formattedDate = "Thursday, December 3, 2026",
            ),
            onAction = {},
            onBackClick = {},
            onRideClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenFailedPreview() {
    FlyDubaiTheme {
        ResultsScreen(
            state = ResultsState(formattedDate = "Thursday, December 3, 2026", hasLoadFailed = true),
            onAction = {},
            onBackClick = {},
            onRideClick = {},
        )
    }
}
