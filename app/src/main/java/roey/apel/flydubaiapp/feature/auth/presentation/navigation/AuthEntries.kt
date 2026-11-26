package roey.apel.flydubaiapp.feature.auth.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import roey.apel.flydubaiapp.feature.auth.presentation.screen.AuthRoot

fun EntryProviderScope<NavKey>.authEntries(
    onAuthenticated: () -> Unit,
) {
    entry<AuthRoute.Auth> {
        AuthRoot(onAuthenticated = onAuthenticated)
    }
}
