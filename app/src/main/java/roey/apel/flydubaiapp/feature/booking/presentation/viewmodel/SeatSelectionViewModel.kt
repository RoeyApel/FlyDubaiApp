package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.errorOrNull
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toRideSummaryUi
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toLabel
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toSeatRows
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

    // The domain seat map; the state holds its UI form with the current selection applied.
    private var seatMap: SeatMap? = null

    init {
        load()
    }

    fun onAction(action: SeatSelectionAction) {
        when (action) {
            is SeatSelectionAction.OnSeatClick -> selectSeat(action.seat)
            SeatSelectionAction.OnBuyClick -> buy()
            SeatSelectionAction.OnRetryClick -> load()
            SeatSelectionAction.OnScreenResume -> refreshSeatMap()
        }
    }

    /**
     * Re-reads the seat map in the background so seats bought in the meantime show as booked, without a
     * loading spinner. If the selected seat was taken, the selection is cleared and the user is told why.
     * A failed refresh keeps the current map: the purchase itself is still checked by the backend.
     */
    private fun refreshSeatMap() {
        // Before the first load finishes there is nothing to refresh; that load already has fresh data.
        if (seatMap == null || _state.value.isLoading) return

        viewModelScope.launch {
            val fresh = (bookingRepository.getSeatMap(route.rideId) as? Result.Success)?.data ?: return@launch
            seatMap = fresh

            var takenSeat: Seat? = null
            _state.update { state ->
                val selected = state.selectedSeat
                val isStillFree = selected == null ||
                    fresh.seats.any { it.isSamePlaceAs(selected) && it.status == SeatStatus.AVAILABLE }
                if (!isStillFree) takenSeat = selected
                val keptSelection = selected.takeIf { isStillFree }
                state.copy(selectedSeat = keptSelection, seats = fresh.toSeatRows(selectedSeat = keptSelection))
            }
            takenSeat?.let { seat ->
                _events.send(
                    SeatSelectionEvent.ShowError(UiText.StringResource(R.string.seat_selection_taken, arrayOf<Any>(seat.toLabel()))),
                )
            }
        }
    }

    private fun load() {
        if (_state.value.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, hasLoadFailed = false) }
            val (rideResult, seatMapResult) = coroutineScope {
                val ride = async { bookingRepository.getRide(route.rideId) }
                val seatMap = async { bookingRepository.getSeatMap(route.rideId) }
                ride.await() to seatMap.await()
            }

            if (rideResult is Result.Success && seatMapResult is Result.Success) {
                seatMap = seatMapResult.data
                _state.update {
                    it.copy(
                        ride = rideResult.data.toRideSummaryUi(),
                        seats = seatMapResult.data.toSeatRows(selectedSeat = it.selectedSeat),
                        isLoading = false,
                    )
                }
            } else {
                // Clear the loading flag before sending: send() suspends until the UI collects the event.
                _state.update { it.copy(isLoading = false, hasLoadFailed = true) }
                val error = rideResult.errorOrNull() ?: seatMapResult.errorOrNull()
                if (error != null) _events.send(SeatSelectionEvent.ShowError(error.toUiText()))
            }
        }
    }

    /** Only free seats can be picked. Tapping the selected seat again clears the selection. */
    private fun selectSeat(seat: Seat) {
        val map = seatMap ?: return
        if (seat.status != SeatStatus.AVAILABLE) return

        _state.update { state ->
            val selected = seat.takeUnless { it.isSamePlaceAs(state.selectedSeat) }
            state.copy(selectedSeat = selected, seats = map.toSeatRows(selectedSeat = selected))
        }
    }

    private fun buy() {
        val seat = _state.value.selectedSeat ?: return
        viewModelScope.launch {
            _events.send(SeatSelectionEvent.NavigateToPayment(route.rideId, seat.row, seat.column))
        }
    }

}
