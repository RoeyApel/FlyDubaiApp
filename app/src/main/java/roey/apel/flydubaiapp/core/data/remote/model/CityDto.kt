package roey.apel.flydubaiapp.core.data.remote.model

import kotlinx.serialization.Serializable

/** `CityResponse` from FlyDubaiBackend. */
@Serializable
data class CityDto(
    val id: Int,
    val name: String,
)
