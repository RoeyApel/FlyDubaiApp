package roey.apel.flydubaiapp.feature.search.presentation.model

import roey.apel.flydubaiapp.core.domain.model.Ride

/** One row of the results list. */
data class RideUi(
    val id: Int,
    val formattedTimeRange: String,
    val formattedDuration: String,
    val formattedPrice: String,
    val busCompanyName: String,
    val busTypeLabel: String,
)

fun Ride.toRideUi(): RideUi = TODO("Format e.g. 9:00AM - 12:30PM, 3.30 Hour, $600.00, A/C Sleeper (2+2)")
