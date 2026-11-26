package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository

@KoinViewModel
class   HistoryViewModel(
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    private val _events = Channel<HistoryEvent>()
    val events: Flow<HistoryEvent> = _events.receiveAsFlow()

    fun onAction(action: HistoryAction) {
        when (action) {
            HistoryAction.OnBackClick -> TODO("Handle OnBackClick")
        }
    }
}
