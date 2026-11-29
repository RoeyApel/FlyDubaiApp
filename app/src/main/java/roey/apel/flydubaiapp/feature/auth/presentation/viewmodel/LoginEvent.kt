package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import roey.apel.flydubaiapp.core.presentation.util.UiText

sealed interface LoginEvent {
    data object NavigateToRegister : LoginEvent
    data class ShowError(val message: UiText) : LoginEvent
}
