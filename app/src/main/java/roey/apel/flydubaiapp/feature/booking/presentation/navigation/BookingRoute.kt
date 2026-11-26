package roey.apel.flydubaiapp.feature.booking.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface BookingRoute : NavKey {
    @Serializable
    data class SeatSelection(val rideId: Int) : BookingRoute

    @Serializable
    data class Payment(
        val rideId: Int,
        val seatRow: Int,
        val seatColumn: Int,
    ) : BookingRoute

    @Serializable
    data class Confirmation(val bookingId: Int) : BookingRoute
}
