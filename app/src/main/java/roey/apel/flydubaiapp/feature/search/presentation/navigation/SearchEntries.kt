package roey.apel.flydubaiapp.feature.search.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import roey.apel.flydubaiapp.feature.search.presentation.screen.ResultsRoot
import roey.apel.flydubaiapp.feature.search.presentation.screen.SearchRoot

fun EntryProviderScope<NavKey>.searchEntries(
    navigate: (NavKey) -> Unit,
    onBack: () -> Unit,
    onNavigateToSeatSelection: (rideId: Int) -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    entry<SearchRoute.Search> {
        SearchRoot(
            onNavigateToResults = { originCityId, destinationCityId, date ->
                navigate(SearchRoute.Results(originCityId, destinationCityId, date))
            },
            onNavigateToHistory = onNavigateToHistory,
        )
    }
    entry<SearchRoute.Results> { route ->
        ResultsRoot(
            route = route,
            onNavigateToSeatSelection = onNavigateToSeatSelection,
            onBack = onBack,
        )
    }
}
