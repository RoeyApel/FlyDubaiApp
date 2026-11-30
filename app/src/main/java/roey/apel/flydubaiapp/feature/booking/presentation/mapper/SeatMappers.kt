package roey.apel.flydubaiapp.feature.booking.presentation.mapper

import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatMap
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUiStatus

/** The seat's name on the ticket: its row number and column letter, e.g. "5C". Columns are 1-based. */
fun Seat.toLabel(): String = "$row${'A' + (column - 1)}"

/** The seat map as rows of seats, with [selectedSeat] marked as selected. */
fun SeatMap.toSeatRows(selectedSeat: Seat?): List<List<SeatUi>> =
    seats
        .groupBy { it.row }
        .toSortedMap()
        .values
        .map { rowSeats ->
            rowSeats.sortedBy { it.column }.map { seat ->
                seat.toSeatUi(isSelected = seat.isSamePlaceAs(selectedSeat))
            }
        }

private fun Seat.toSeatUi(isSelected: Boolean): SeatUi = SeatUi(
    seat = this,
    label = toLabel(),
    status = when {
        status == SeatStatus.MINE -> SeatUiStatus.MINE
        status == SeatStatus.BOOKED -> SeatUiStatus.BOOKED
        isSelected -> SeatUiStatus.SELECTED
        else -> SeatUiStatus.AVAILABLE
    },
)

