package roey.apel.flydubaiapp.feature.booking.domain.model

import roey.apel.flydubaiapp.core.domain.model.BusType

/** Bus layout for one ride. Seats not in [takenSeats] are available. */
data class SeatMap(
    val rows: Int,
    val columns: Int,
    val busType: BusType,
    val takenSeats: List<TakenSeat>,
)

data class TakenSeat(
    val seat: Seat,
    val isMine: Boolean,
)
