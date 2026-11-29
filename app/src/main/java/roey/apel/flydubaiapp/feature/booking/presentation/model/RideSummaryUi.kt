package roey.apel.flydubaiapp.feature.booking.presentation.model

import roey.apel.flydubaiapp.core.domain.model.Ride

/** The trip summary card above the seat map. */
data class RideSummaryUi(
    val formattedTimeRange: String,
    val busCompanyName: String,
    val busTypeLabel: String,
    val formattedPrice: String,
    val formattedDuration: String,
)

// TODO: stay consistent - either use mappers or directly after the data class
fun Ride.toRideSummaryUi(): RideSummaryUi = TODO("Format the ride for the summary card")
