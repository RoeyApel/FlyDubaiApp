package roey.apel.flydubaiapp.core.data.remote.model

import kotlinx.serialization.Serializable

/** `RideResponse` from FlyDubaiBackend. Dates are ISO-8601 strings, price is a decimal string. */
@Serializable
data class RideDto(
    val id: Int,
    val origin: CityDto,
    val destination: CityDto,
    val departureAt: String,
    val arrivalAt: String,
    val durationMinutes: Int,
    val price: String,
    val bus: BusDto,
)
