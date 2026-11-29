package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository
import roey.apel.flydubaiapp.feature.search.presentation.mapper.toRideUi
import roey.apel.flydubaiapp.feature.search.presentation.navigation.SearchRoute

@KoinViewModel
class ResultsViewModel(
    @InjectedParam private val route: SearchRoute.Results,
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val date = LocalDate.parse(route.date)

    private val _state = MutableStateFlow(
        ResultsState(formattedDate = date.format(DateFormatter)),
    )
    val state: StateFlow<ResultsState> = _state.asStateFlow()

    private val _events = Channel<ResultsEvent>()
    val events: Flow<ResultsEvent> = _events.receiveAsFlow()

    init {
        loadRides()
    }

    fun onAction(action: ResultsAction) {
        when (action) {
            is ResultsAction.OnRideClick -> viewModelScope.launch {
                _events.send(ResultsEvent.NavigateToSeatSelection(action.rideId))
            }
            ResultsAction.OnBackClick -> viewModelScope.launch {
                _events.send(ResultsEvent.NavigateBack)
            }
            ResultsAction.OnRetryClick -> loadRides()
        }
    }

    private fun loadRides() {
        if (_state.value.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, hasLoadFailed = false) }
            val result = searchRepository.searchRides(
                originCityId = route.originCityId,
                destinationCityId = route.destinationCityId,
                date = date,
            )
            when (result) {
                is Result.Success -> _state.update {
                    it.copy(
                        originCityName = result.data.origin.name,
                        destinationCityName = result.data.destination.name,
                        rides = result.data.rides.map { ride -> ride.toRideUi() },
                        isLoading = false,
                    )
                }
                is Result.Error -> {
                    // Clear the loading flag before sending: send() suspends until the UI collects the event.
                    _state.update { it.copy(isLoading = false, hasLoadFailed = true) }
                    _events.send(ResultsEvent.ShowError(result.error.toUiText()))
                }
            }
        }
    }

    private companion object {
        val DateFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
    }
}
