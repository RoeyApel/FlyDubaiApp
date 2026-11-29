package roey.apel.flydubaiapp.feature.booking.presentation.model

/** The trip summary card above the seat map. */
data class RideSummaryUi(
    val formattedTimeRange: String,
    val busCompanyName: String,
    val busTypeLabel: String,
    val formattedPrice: String,
    val formattedDuration: String,
)
