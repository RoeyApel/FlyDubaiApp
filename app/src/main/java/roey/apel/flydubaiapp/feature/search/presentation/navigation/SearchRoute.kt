package roey.apel.flydubaiapp.feature.search.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface SearchRoute : NavKey {
    @Serializable
    data object Search : SearchRoute

    /** [date] is ISO `yyyy-MM-dd`, the format `GET /rides` expects. */
    @Serializable
    data class Results(
        val originCityId: Int,
        val destinationCityId: Int,
        val date: String,
    ) : SearchRoute
}
