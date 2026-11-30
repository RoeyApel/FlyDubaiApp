package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface RegisterEvent {
    data class ShowError(val message: UiText) : RegisterEvent
}
