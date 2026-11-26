package roey.apel.flydubaiapp.feature.booking.domain.model

import java.math.BigDecimal
import java.time.Instant

/** A purchased ticket, as shown on the confirmation and trip history screens. */
data class Booking(
    val id: Int,
    val originCityName: String,
    val destinationCityName: String,
    val departureAt: Instant,
    val arrivalAt: Instant,
    val busCompanyName: String,
    val seat: Seat,
    val amountPaid: BigDecimal,
    val cardLast4: String,
    val transactionNumber: String,
)
