package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

import roey.apel.flydubaiapp.feature.history.presentation.model.TripUi

data class HistoryState(
    val trips: List<TripUi> = emptyList(),
    val isLoading: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && trips.isEmpty()
}
