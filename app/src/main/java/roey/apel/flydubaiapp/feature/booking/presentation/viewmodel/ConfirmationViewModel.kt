package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@KoinViewModel
class ConfirmationViewModel(
    @InjectedParam private val route: BookingRoute.Confirmation,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ConfirmationState())
    val state: StateFlow<ConfirmationState> = _state.asStateFlow()

    private val _events = Channel<ConfirmationEvent>()
    val events: Flow<ConfirmationEvent> = _events.receiveAsFlow()

    fun onAction(action: ConfirmationAction) {
        when (action) {
            ConfirmationAction.OnBackToHomeClick -> TODO("Handle OnBackToHomeClick")
        }
    }
}
