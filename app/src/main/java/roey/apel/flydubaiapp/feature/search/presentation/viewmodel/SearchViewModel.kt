package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository

@KoinViewModel
class SearchViewModel(
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _events = Channel<SearchEvent>()
    val events: Flow<SearchEvent> = _events.receiveAsFlow()

    init {
        loadCities()
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnOriginCitySelect -> _state.update {
                it.copy(
                    originCity = action.city,
                    // A trip needs two different cities, so picking the same one clears the other side.
                    destinationCity = it.destinationCity?.takeUnless { destination -> destination == action.city },
                )
            }
            is SearchAction.OnDestinationCitySelect -> _state.update {
                it.copy(
                    destinationCity = action.city,
                    originCity = it.originCity?.takeUnless { origin -> origin == action.city },
                )
            }
            SearchAction.OnSwapCitiesClick -> _state.update {
                it.copy(originCity = it.destinationCity, destinationCity = it.originCity)
            }
            is SearchAction.OnDateSelect -> _state.update { it.copy(date = action.date) }
            SearchAction.OnSearchClick -> search()
            SearchAction.OnHistoryClick -> viewModelScope.launch {
                _events.send(SearchEvent.NavigateToHistory)
            }
            SearchAction.OnRetryLoadCitiesClick -> loadCities()
        }
    }

    private fun loadCities() {
        if (_state.value.isLoadingCities) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingCities = true, hasCitiesLoadFailed = false) }
            when (val result = searchRepository.getCities()) {
                is Result.Success -> _state.update {
                    it.copy(cities = result.data, isLoadingCities = false)
                }
                is Result.Error -> {
                    // Clear the loading flag before sending: send() suspends until the UI collects the event.
                    _state.update { it.copy(isLoadingCities = false, hasCitiesLoadFailed = true) }
                    _events.send(SearchEvent.ShowError(result.error.toUiText()))
                }
            }
        }
    }

    private fun search() {
        val form = _state.value
        val origin = form.originCity ?: return
        val destination = form.destinationCity ?: return
        val date = form.date ?: return

        viewModelScope.launch {
            _events.send(
                SearchEvent.NavigateToResults(
                    originCityId = origin.id,
                    destinationCityId = destination.id,
                    // LocalDate.toString() is ISO yyyy-MM-dd, the format GET /rides expects.
                    date = date.toString(),
                ),
            )
        }
    }
}
