package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.history.presentation.mapper.toTripUi

/** Read-only: it follows the saved trips, and the back button just navigates, so it has no actions or events. */
@KoinViewModel
class HistoryViewModel(
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    // Loading until Room emits the first list, so an empty history never flashes before the trips appear.
    private val _state = MutableStateFlow(HistoryState(isLoading = true))
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    init {
        observeTrips()
    }

    private fun observeTrips() {
        bookingRepository.observeBookings()
            .onEach { bookings ->
                _state.update { it.copy(trips = bookings.map { booking -> booking.toTripUi() }, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }
}
