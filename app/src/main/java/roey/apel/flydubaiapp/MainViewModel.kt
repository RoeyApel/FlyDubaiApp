package roey.apel.flydubaiapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

// TODO: usually it isn't handled this way, but if you do then you should move these to the presentation layer

/** Follows the stored session for the whole app: login, logout, expiry and 401s all show up here. */
class MainViewModel(
    sessionStorage: SessionStorage,
) : ViewModel() {

    val state: StateFlow<MainState> = sessionStorage.observeIsLoggedIn()
        .map { isLoggedIn -> MainState(isCheckingSession = false, isLoggedIn = isLoggedIn) }
        // Eagerly: the app root always needs the session, even while briefly in the background.
        .stateIn(viewModelScope, SharingStarted.Eagerly, MainState())
}
