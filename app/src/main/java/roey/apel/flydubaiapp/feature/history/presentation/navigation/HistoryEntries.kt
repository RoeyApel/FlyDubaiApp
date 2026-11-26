package roey.apel.flydubaiapp.feature.history.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import roey.apel.flydubaiapp.feature.history.presentation.screen.HistoryRoot

fun EntryProviderScope<NavKey>.historyEntries(
    onBack: () -> Unit,
) {
    entry<HistoryRoute.History> {
        HistoryRoot(onBack = onBack)
    }
}
