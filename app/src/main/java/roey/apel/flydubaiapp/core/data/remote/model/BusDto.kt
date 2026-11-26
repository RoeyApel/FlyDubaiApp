package roey.apel.flydubaiapp.core.data.remote.model

import kotlinx.serialization.Serializable

/** `BusResponse` from FlyDubaiBackend. */
@Serializable
data class BusDto(
    val id: Int,
    val type: String,
    val company: BusCompanyDto,
)

/** `BusCompanyResponse` from FlyDubaiBackend. */
@Serializable
data class BusCompanyDto(
    val id: Int,
    val name: String,
)
