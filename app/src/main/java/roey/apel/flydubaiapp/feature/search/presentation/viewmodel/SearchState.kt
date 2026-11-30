package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import java.time.LocalDate
import roey.apel.flydubaiapp.core.domain.model.City

data class SearchState(
    /** The signed-in user's first name for the greeting, or null until the session is read. */
    val userFirstName: String? = null,
    val cities: List<City> = emptyList(),
    val originCity: City? = null,
    val destinationCity: City? = null,
    val date: LocalDate? = null,
    val isLoadingCities: Boolean = false,
    val hasCitiesLoadFailed: Boolean = false,
    val isLogoutDialogVisible: Boolean = false,
) {
    val canSearch: Boolean
        get() = originCity != null && destinationCity != null && date != null
}
