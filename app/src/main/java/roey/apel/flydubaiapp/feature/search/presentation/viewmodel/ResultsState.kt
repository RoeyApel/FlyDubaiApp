package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import roey.apel.flydubaiapp.feature.search.presentation.model.RideUi

data class ResultsState(
    val originCityName: String = "",
    val destinationCityName: String = "",
    val formattedDate: String = "",
    val rides: List<RideUi> = emptyList(),
    val isLoading: Boolean = false,
    val hasLoadFailed: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && !hasLoadFailed && rides.isEmpty()
}
