package roey.apel.flydubaiapp.core.domain.model

import java.math.BigDecimal
import java.time.Instant

// TODO
/** One bus trip. Shared by search (results list) and booking (seat selection summary). */
data class Ride(
    val id: Int,
    val origin: City,
    val destination: City,
    val departureAt: Instant, // use kotlin's Instant not Java
    val arrivalAt: Instant,
    val durationMinutes: Int,
    val price: BigDecimal, // why
    val busCompanyName: String,
    val busType: BusType,
)
