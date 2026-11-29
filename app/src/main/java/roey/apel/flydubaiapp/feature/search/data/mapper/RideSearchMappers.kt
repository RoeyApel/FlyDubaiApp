package roey.apel.flydubaiapp.feature.search.data.mapper

import java.time.LocalDate
import roey.apel.flydubaiapp.core.data.mapper.toCity
import roey.apel.flydubaiapp.core.data.mapper.toRide
import roey.apel.flydubaiapp.feature.search.data.remote.model.RideSearchResponseDto
import roey.apel.flydubaiapp.feature.search.domain.model.RideSearchResult

fun RideSearchResponseDto.toRideSearchResult(): RideSearchResult = RideSearchResult(
    origin = origin.toCity(),
    destination = destination.toCity(),
    date = LocalDate.parse(date),
    rides = rides.map { it.toRide() },
)
