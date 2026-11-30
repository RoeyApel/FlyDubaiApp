package roey.apel.flydubaiapp.feature.booking.presentation.model

import roey.apel.flydubaiapp.core.presentation.util.UiText

/** The route header and trip summary card above the seat map. */
data class RideSummaryUi(
    val originCityName: String,
    val destinationCityName: String,
    val formattedDate: String,
    val formattedTimeRange: String,
    val busCompanyName: String,
    val busTypeLabel: UiText,
    val formattedPrice: String,
    val formattedDuration: String,
)
