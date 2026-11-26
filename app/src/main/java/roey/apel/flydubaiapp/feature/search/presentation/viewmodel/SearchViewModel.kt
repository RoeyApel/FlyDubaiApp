package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository

@KoinViewModel
class SearchViewModel(
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _events = Channel<SearchEvent>()
    val events: Flow<SearchEvent> = _events.receiveAsFlow()

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnOriginCitySelect -> TODO("Handle OnOriginCitySelect")
            is SearchAction.OnDestinationCitySelect -> TODO("Handle OnDestinationCitySelect")
            SearchAction.OnSwapCitiesClick -> TODO("Handle OnSwapCitiesClick")
            is SearchAction.OnDateSelect -> TODO("Handle OnDateSelect")
            SearchAction.OnSearchClick -> TODO("Handle OnSearchClick")
            SearchAction.OnHistoryClick -> TODO("Handle OnHistoryClick")
        }
    }
}
