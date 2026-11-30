package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.presentation.model.RideSummaryUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi

data class SeatSelectionState(
    val ride: RideSummaryUi? = null,
    val seats: List<List<SeatUi>> = emptyList(),
    val selectedSeat: Seat? = null,
    val isLoading: Boolean = false,
    val hasLoadFailed: Boolean = false,
) {
    val canBuy: Boolean
        get() = selectedSeat != null
}
