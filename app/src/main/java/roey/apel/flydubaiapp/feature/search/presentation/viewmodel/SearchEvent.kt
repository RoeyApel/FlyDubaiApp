package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface SearchEvent {
    data class NavigateToResults(val originCityId: Int, val destinationCityId: Int, val date: String) : SearchEvent
    data object NavigateToHistory : SearchEvent
    data class ShowError(val message: UiText) : SearchEvent
}
