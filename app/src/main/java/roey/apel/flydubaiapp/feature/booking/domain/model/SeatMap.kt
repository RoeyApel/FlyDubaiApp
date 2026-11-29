package roey.apel.flydubaiapp.feature.booking.domain.model

import roey.apel.flydubaiapp.core.domain.model.BusType

/** Bus layout for one ride. [seats] holds every seat of the bus, each with its own status. */
data class SeatMap(
    val rows: Int,
    val columns: Int,
    val busType: BusType,
    val seats: List<Seat>,
)
