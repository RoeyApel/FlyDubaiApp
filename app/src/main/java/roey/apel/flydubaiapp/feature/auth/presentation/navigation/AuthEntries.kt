package roey.apel.flydubaiapp.feature.auth.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import roey.apel.flydubaiapp.feature.auth.presentation.screen.LoginRoot
import roey.apel.flydubaiapp.feature.auth.presentation.screen.RegisterRoot

fun EntryProviderScope<NavKey>.authEntries(
    navigate: (NavKey) -> Unit,
    onBack: () -> Unit,
) {
    entry<AuthRoute.Login> {
        LoginRoot(
            onNavigateToRegister = { navigate(AuthRoute.Register) },
        )
    }
    entry<AuthRoute.Register> {
        RegisterRoot(
            // Register is always opened from Login, so going back returns there.
            onNavigateToLogin = onBack,
        )
    }
}
