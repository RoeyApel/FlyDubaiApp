package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

sealed interface HistoryEvent {
    data object NavigateBack : HistoryEvent
}
