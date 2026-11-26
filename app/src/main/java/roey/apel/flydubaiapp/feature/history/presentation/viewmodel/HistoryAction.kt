package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

sealed interface HistoryAction {
    data object OnBackClick : HistoryAction
}
