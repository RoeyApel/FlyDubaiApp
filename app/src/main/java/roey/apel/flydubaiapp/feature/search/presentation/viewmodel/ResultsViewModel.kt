package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository
import roey.apel.flydubaiapp.feature.search.presentation.navigation.SearchRoute

@KoinViewModel
class ResultsViewModel(
    @InjectedParam private val route: SearchRoute.Results,
    private val searchRepository: SearchRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ResultsState())
    val state: StateFlow<ResultsState> = _state.asStateFlow()

    private val _events = Channel<ResultsEvent>()
    val events: Flow<ResultsEvent> = _events.receiveAsFlow()

    fun onAction(action: ResultsAction) {
        when (action) {
            is ResultsAction.OnRideClick -> TODO("Handle OnRideClick")
            ResultsAction.OnBackClick -> TODO("Handle OnBackClick")
        }
    }
}
