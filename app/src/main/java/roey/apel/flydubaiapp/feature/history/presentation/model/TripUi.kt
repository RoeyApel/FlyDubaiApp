package roey.apel.flydubaiapp.feature.history.presentation.model

/** One purchased trip in the history list. */
data class TripUi(
    val id: Int,
    val route: String,
    val formattedDate: String,
    val formattedTimeRange: String,
    val busCompanyName: String,
    val seatLabel: String,
    val formattedAmountPaid: String,
    val transactionNumber: String,
)
