package roey.apel.flydubaiapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

/**
 * The app's single back stack and NavDisplay. Features only receive navigation callbacks.
 * Moving between the logged-in and logged-out parts of the app is driven by [isLoggedIn] alone.
 */
@Composable
fun AppNavGraph(
    isLoggedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(startRoute(isLoggedIn))
    val navigate: (NavKey) -> Unit = { backStack.add(it) }
    val onBack: () -> Unit = { backStack.removeLastOrNull() }
    val navigateToHome: () -> Unit = {
        backStack.clear()
        backStack.add(SearchRoute.Search)
    }
    // Finished booking flows are dropped from the stack, so back from the history lands on the home screen.
    val navigateToHomeThenHistory: () -> Unit = {
        navigateToHome()
        backStack.add(HistoryRoute.History)
    }

    // Runs on login, logout, token expiry and 401s, and when a restored back stack no longer
    // matches the session. Auth screens are only reachable while logged out, and vice versa.
    LaunchedEffect(isLoggedIn) {
        val isOnAuthScreens = backStack.all { it is AuthRoute }
        if (isLoggedIn == isOnAuthScreens) {
            backStack.clear()
            backStack.add(startRoute(isLoggedIn))
        }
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
            authEntries(
                navigate = navigate,
                onBack = onBack,
            )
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
                onNavigateToHistory = navigateToHomeThenHistory,
            )
            historyEntries(onBack = onBack)
        },
    )
}

private fun startRoute(isLoggedIn: Boolean): NavKey =
    if (isLoggedIn) SearchRoute.Search else AuthRoute.Login
