package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

sealed interface ResultsAction {
    data class OnRideClick(val rideId: Int) : ResultsAction
    data object OnBackClick : ResultsAction
    data object OnRetryClick : ResultsAction
}
