package roey.apel.flydubaiapp.feature.history.presentation.model

import roey.apel.flydubaiapp.feature.booking.domain.model.Booking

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

fun Booking.toTripUi(): TripUi = TODO("Format the booking for the history list")
