package roey.apel.flydubaiapp.feature.search.data.remote.model

import kotlinx.serialization.Serializable
import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.data.remote.model.RideDto

/** `RideSearchResponse` from FlyDubaiBackend. */
@Serializable
data class RideSearchResponseDto(
    val origin: CityDto,
    val destination: CityDto,
    val date: String,
    val rides: List<RideDto>,
)
