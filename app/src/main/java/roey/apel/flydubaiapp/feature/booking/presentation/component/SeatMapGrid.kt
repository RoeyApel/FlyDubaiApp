package roey.apel.flydubaiapp.feature.booking.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUiStatus
import roey.apel.flydubaiapp.feature.booking.presentation.util.SeatSelectionTestTags
import roey.apel.flydubaiapp.feature.booking.presentation.util.seatSelectionTag

private val SeatSize = 40.dp
private val SeatSpacing = 8.dp
private val AisleWidth = 24.dp
private val RowLabelWidth = 24.dp

/** Seat grid with an aisle in the middle (between columns B and C on a 2+2 bus), plus the Booked / Available / Selected / Your seat legend. */
@Composable
fun SeatMapGrid(
    seats: List<List<SeatUi>>,
    onSeatClick: (Seat) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = seats.firstOrNull()?.size ?: 0
    val aisleAfterColumn = columns / 2

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SeatSpacing),
    ) {
        SeatLegend()
        Spacer(modifier = Modifier.size(SeatSpacing))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(RowLabelWidth))
            for (column in 1..columns) {
                if (column == aisleAfterColumn + 1) Spacer(modifier = Modifier.width(AisleWidth))
                Text(
                    text = ('A' + (column - 1)).toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(SeatSize)
                        .padding(horizontal = SeatSpacing / 2),
                )
            }
        }
        seats.forEach { rowSeats ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = rowSeats.first().seat.row.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(RowLabelWidth),
                )
                rowSeats.forEachIndexed { index, seat ->
                    if (index == aisleAfterColumn) Spacer(modifier = Modifier.width(AisleWidth))
                    SeatCell(seat = seat, onClick = { onSeatClick(seat.seat) })
                }
            }
        }
    }
}

@Composable
private fun SeatCell(
    seat: SeatUi,
    onClick: () -> Unit,
) {
    val description = stringResource(seat.status.descriptionRes(), seat.label)
    val isClickable = seat.status == SeatUiStatus.AVAILABLE || seat.status == SeatUiStatus.SELECTED

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(horizontal = SeatSpacing / 2)
            .size(SeatSize)
            .clip(RoundedCornerShape(8.dp))
            .background(seat.status.color())
            .then(if (isClickable) Modifier.clickable(onClick = onClick) else Modifier)
            .seatSelectionTag(SeatSelectionTestTags.seat(seat.label))
            .semantics { contentDescription = description },
    ) {
        if (seat.status == SeatUiStatus.SELECTED || seat.status == SeatUiStatus.MINE) {
            Text(
                text = seat.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun SeatLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendItem(color = FlyDubaiColors.SeatBooked, label = stringResource(R.string.seat_legend_booked))
        LegendItem(color = FlyDubaiColors.SeatAvailable, label = stringResource(R.string.seat_legend_available))
        LegendItem(color = FlyDubaiColors.SeatSelected, label = stringResource(R.string.seat_legend_selected))
        LegendItem(color = FlyDubaiColors.SeatMine, label = stringResource(R.string.seat_legend_your_seat))
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun SeatUiStatus.color(): Color = when (this) {
    SeatUiStatus.AVAILABLE -> FlyDubaiColors.SeatAvailable
    SeatUiStatus.BOOKED -> FlyDubaiColors.SeatBooked
    SeatUiStatus.SELECTED -> FlyDubaiColors.SeatSelected
    SeatUiStatus.MINE -> FlyDubaiColors.SeatMine
}

private fun SeatUiStatus.descriptionRes(): Int = when (this) {
    SeatUiStatus.AVAILABLE -> R.string.seat_description_available
    SeatUiStatus.BOOKED -> R.string.seat_description_booked
    SeatUiStatus.SELECTED -> R.string.seat_description_selected
    SeatUiStatus.MINE -> R.string.seat_description_mine
}

@Preview(showBackground = true)
@Composable
private fun SeatMapGridPreview() {
    fun seat(row: Int, column: Int, status: SeatStatus, ui: SeatUiStatus) = SeatUi(
        seat = Seat(row, column, status),
        label = "$row${'A' + (column - 1)}",
        status = ui,
    )
    FlyDubaiTheme {
        SeatMapGrid(
            seats = listOf(
                listOf(
                    seat(1, 1, SeatStatus.BOOKED, SeatUiStatus.BOOKED),
                    seat(1, 2, SeatStatus.AVAILABLE, SeatUiStatus.AVAILABLE),
                    seat(1, 3, SeatStatus.AVAILABLE, SeatUiStatus.SELECTED),
                    seat(1, 4, SeatStatus.MINE, SeatUiStatus.MINE),
                ),
                listOf(
                    seat(2, 1, SeatStatus.AVAILABLE, SeatUiStatus.AVAILABLE),
                    seat(2, 2, SeatStatus.BOOKED, SeatUiStatus.BOOKED),
                    seat(2, 3, SeatStatus.AVAILABLE, SeatUiStatus.AVAILABLE),
                    seat(2, 4, SeatStatus.AVAILABLE, SeatUiStatus.AVAILABLE),
                ),
            ),
            onSeatClick = {},
        )
    }
}
