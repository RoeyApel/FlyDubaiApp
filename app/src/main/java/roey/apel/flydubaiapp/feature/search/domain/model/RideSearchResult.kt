package roey.apel.flydubaiapp.feature.search.domain.model

import java.time.LocalDate
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride

/** The rides for one route on one (UTC) day, together with the cities the server resolved. */
data class RideSearchResult(
    val origin: City,
    val destination: City,
    val date: LocalDate,
    val rides: List<Ride>,
)
