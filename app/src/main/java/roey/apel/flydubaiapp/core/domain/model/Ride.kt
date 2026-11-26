package roey.apel.flydubaiapp.core.domain.model

import java.math.BigDecimal
import java.time.Instant

/** One bus trip. Shared by search (results list) and booking (seat selection summary). */
data class Ride(
    val id: Int,
    val origin: City,
    val destination: City,
    val departureAt: Instant,
    val arrivalAt: Instant,
    val durationMinutes: Int,
    val price: BigDecimal,
    val busCompanyName: String,
    val busType: BusType,
)
