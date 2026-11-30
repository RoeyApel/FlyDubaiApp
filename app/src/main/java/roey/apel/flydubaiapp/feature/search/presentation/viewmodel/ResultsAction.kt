package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

sealed interface ResultsAction {
    data object OnRetryClick : ResultsAction
}
