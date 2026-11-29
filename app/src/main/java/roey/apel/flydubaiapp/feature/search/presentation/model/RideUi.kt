package roey.apel.flydubaiapp.feature.search.presentation.model

import roey.apel.flydubaiapp.core.presentation.util.UiText

/** One row of the results list. */
data class RideUi(
    val id: Int,
    val formattedTimeRange: String,
    val formattedDuration: String,
    val formattedPrice: String,
    val busCompanyName: String,
    val busTypeLabel: UiText,
)
