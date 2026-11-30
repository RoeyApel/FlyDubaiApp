package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import java.time.LocalDate
import roey.apel.flydubaiapp.core.domain.model.City

sealed interface SearchAction {
    data class OnOriginCitySelect(val city: City) : SearchAction
    data class OnDestinationCitySelect(val city: City) : SearchAction
    data object OnSwapCitiesClick : SearchAction
    data class OnDateSelect(val date: LocalDate) : SearchAction
    data object OnSearchClick : SearchAction
    data object OnRetryLoadCitiesClick : SearchAction
    data object OnLogoutClick : SearchAction
    data object OnLogoutConfirm : SearchAction
    data object OnLogoutDismiss : SearchAction
}
