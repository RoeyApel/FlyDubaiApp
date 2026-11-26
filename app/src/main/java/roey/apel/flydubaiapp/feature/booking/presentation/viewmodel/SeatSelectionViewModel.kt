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
class SeatSelectionViewModel(
    @InjectedParam private val route: BookingRoute.SeatSelection,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SeatSelectionState())
    val state: StateFlow<SeatSelectionState> = _state.asStateFlow()

    private val _events = Channel<SeatSelectionEvent>()
    val events: Flow<SeatSelectionEvent> = _events.receiveAsFlow()

    fun onAction(action: SeatSelectionAction) {
        when (action) {
            is SeatSelectionAction.OnSeatClick -> TODO("Handle OnSeatClick")
            SeatSelectionAction.OnBuyClick -> TODO("Handle OnBuyClick")
            SeatSelectionAction.OnBackClick -> TODO("Handle OnBackClick")
        }
    }
}
