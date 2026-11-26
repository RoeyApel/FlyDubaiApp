package roey.apel.flydubaiapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import roey.apel.flydubaiapp.feature.auth.presentation.navigation.AuthRoute
import roey.apel.flydubaiapp.feature.auth.presentation.navigation.authEntries
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.bookingEntries
import roey.apel.flydubaiapp.feature.history.presentation.navigation.HistoryRoute
import roey.apel.flydubaiapp.feature.history.presentation.navigation.historyEntries
import roey.apel.flydubaiapp.feature.search.presentation.navigation.SearchRoute
import roey.apel.flydubaiapp.feature.search.presentation.navigation.searchEntries

/** The app's single back stack and NavDisplay. Features only receive navigation callbacks. */
@Composable
fun AppNavGraph(modifier: Modifier = Modifier) {
    // TODO: start on SearchRoute.Search when a token is already stored.
    val backStack = rememberNavBackStack(AuthRoute.Auth)
    val navigate: (NavKey) -> Unit = { backStack.add(it) }
    val onBack: () -> Unit = { backStack.removeLastOrNull() }
    val navigateToHome: () -> Unit = {
        backStack.clear()
        backStack.add(SearchRoute.Search)
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = onBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            authEntries(onAuthenticated = navigateToHome)
            searchEntries(
                navigate = navigate,
                onBack = onBack,
                onNavigateToSeatSelection = { rideId -> navigate(BookingRoute.SeatSelection(rideId)) },
                onNavigateToHistory = { navigate(HistoryRoute.History) },
            )
            bookingEntries(
                navigate = navigate,
                onBack = onBack,
                onBackToHome = navigateToHome,
            )
            historyEntries(onBack = onBack)
        },
    )
}
