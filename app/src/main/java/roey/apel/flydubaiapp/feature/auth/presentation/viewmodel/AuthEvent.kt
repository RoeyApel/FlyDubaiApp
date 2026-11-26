package roey.apel.flydubaiapp.feature.auth.presentation.viewmodel

import roey.apel.flydubaiapp.core.util.UiText

sealed interface AuthEvent {
    data object AuthSuccess : AuthEvent
    data class ShowError(val message: UiText) : AuthEvent
}
