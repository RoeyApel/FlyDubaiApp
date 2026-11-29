package roey.apel.flydubaiapp.feature.booking.domain.model

import roey.apel.flydubaiapp.core.domain.model.BusType

/** Bus layout for one ride. Seats not in [takenSeats] are available. */
data class SeatMap(
    val rows: Int,
    val columns: Int,
    val busType: BusType,
    val takenSeats: List<TakenSeat>,
)

// TODO: i would not save this as a different data structure, instead attach SeatStatus to the seat data structure
data class TakenSeat(
    val seat: Seat,
    val isMine: Boolean,
)
