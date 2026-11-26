package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import roey.apel.flydubaiapp.core.util.UiText

sealed interface RegisterEvent {
    data object NavigateToLogin : RegisterEvent
    data class ShowError(val message: UiText) : RegisterEvent
}
