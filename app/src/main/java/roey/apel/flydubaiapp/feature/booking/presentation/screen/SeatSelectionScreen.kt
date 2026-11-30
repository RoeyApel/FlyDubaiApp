package roey.apel.flydubaiapp.feature.booking.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.component.MessageWithRetry
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.core.presentation.component.PurpleHeader
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.designsystem.component.FlyDubaiPrimaryButton
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.presentation.component.RideSummaryCard
import roey.apel.flydubaiapp.feature.booking.presentation.component.SeatMapGrid
import roey.apel.flydubaiapp.feature.booking.presentation.model.RideSummaryUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUiStatus
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute
import roey.apel.flydubaiapp.feature.booking.presentation.util.SeatSelectionTestTags
import roey.apel.flydubaiapp.feature.booking.presentation.util.seatSelectionTag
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
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is SeatSelectionEvent.NavigateToPayment -> onNavigateToPayment(event.rideId, event.seatRow, event.seatColumn)
            is SeatSelectionEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    // Runs on every return to this screen (from payment or the background), so seats taken meanwhile show as booked.
    LifecycleResumeEffect(viewModel) {
        viewModel.onAction(SeatSelectionAction.OnScreenResume)
        onPauseOrDispose { }
    }

    SeatSelectionScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun SeatSelectionScreen(
    state: SeatSelectionState,
    onAction: (SeatSelectionAction) -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val isSeatMapShown = !state.isLoading && !state.hasLoadFailed

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        // Pinned to the bottom so buying never needs a scroll past the whole bus.
        bottomBar = {
            if (isSeatMapShown) {
                Surface(shadowElevation = 8.dp) {
                    FlyDubaiPrimaryButton(
                        text = stringResource(R.string.seat_buy),
                        onClick = { onAction(SeatSelectionAction.OnBuyClick) },
                        enabled = state.canBuy,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .seatSelectionTag(SeatSelectionTestTags.BUY_BUTTON),
                    )
                }
            }
        },
        // The header draws behind the status bar and pads itself.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            PurpleHeader(
                title = stringResource(R.string.seat_title),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.seatSelectionTag(SeatSelectionTestTags.BACK_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            ) {
                state.ride?.let { ride ->
                    Text(
                        text = stringResource(R.string.results_route, ride.originCityName, ride.destinationCityName),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = ride.formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .seatSelectionTag(SeatSelectionTestTags.LOADING),
                    )
                    state.hasLoadFailed -> MessageWithRetry(
                        message = stringResource(R.string.seat_failed),
                        retryLabel = stringResource(R.string.common_retry),
                        onRetry = { onAction(SeatSelectionAction.OnRetryClick) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .seatSelectionTag(SeatSelectionTestTags.ERROR),
                        retryButtonModifier = Modifier.seatSelectionTag(SeatSelectionTestTags.RETRY_BUTTON),
                    )
                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        state.ride?.let { ride -> RideSummaryCard(ride = ride) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            SeatMapGrid(
                                seats = state.seats,
                                onSeatClick = { onAction(SeatSelectionAction.OnSeatClick(it)) },
                                modifier = Modifier
                                    .padding(16.dp)
                                    .seatSelectionTag(SeatSelectionTestTags.SEAT_MAP),
                            )
                        }
                    }
                }
            }
        }
    }
}

private val PreviewRide = RideSummaryUi(
    originCityName = "Tel Aviv",
    destinationCityName = "Jerusalem",
    formattedDate = "Nov 30, 2026",
    formattedTimeRange = "5:00 AM - 6:00 AM",
    busCompanyName = "Egged",
    busTypeLabel = UiText.DynamicString("A/C Sleeper (2+2)"),
    formattedPrice = "$33.50",
    formattedDuration = "1h",
)

private fun previewSeats(selected: Pair<Int, Int>? = null): List<List<SeatUi>> =
    (1..4).map { row ->
        (1..4).map { column ->
            val isBooked = (row + column) % 3 == 0
            val isSelected = selected == row to column
            SeatUi(
                seat = Seat(row, column, if (isBooked) SeatStatus.BOOKED else SeatStatus.AVAILABLE),
                label = "$row${'A' + (column - 1)}",
                status = when {
                    isBooked -> SeatUiStatus.BOOKED
                    isSelected -> SeatUiStatus.SELECTED
                    else -> SeatUiStatus.AVAILABLE
                },
            )
        }
    }

@Preview(showBackground = true)
@Composable
private fun SeatSelectionScreenPreview() {
    FlyDubaiTheme {
        SeatSelectionScreen(
            state = SeatSelectionState(
                ride = PreviewRide,
                seats = previewSeats(selected = 2 to 3),
                selectedSeat = Seat(2, 3, SeatStatus.AVAILABLE),
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SeatSelectionScreenFailedPreview() {
    FlyDubaiTheme {
        SeatSelectionScreen(state = SeatSelectionState(hasLoadFailed = true), onAction = {}, onBackClick = {})
    }
}
