package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface ResultsEvent {
    data class ShowError(val message: UiText) : ResultsEvent
}
