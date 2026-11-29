package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import java.time.LocalDate
import roey.apel.flydubaiapp.core.domain.model.City

data class SearchState(
    val cities: List<City> = emptyList(),
    val originCity: City? = null,
    val destinationCity: City? = null,
    val date: LocalDate? = null,
    val isLoadingCities: Boolean = false,
    val hasCitiesLoadFailed: Boolean = false,
) {
    val canSearch: Boolean
        get() = originCity != null && destinationCity != null && date != null
}
