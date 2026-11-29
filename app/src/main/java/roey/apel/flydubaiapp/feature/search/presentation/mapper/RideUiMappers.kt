package roey.apel.flydubaiapp.feature.search.presentation.mapper

import java.text.NumberFormat
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.toJavaInstant
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.feature.search.presentation.model.RideUi

// Times are shown in UTC, the same zone the backend uses for the search day.
private val TimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(ZoneOffset.UTC)

fun Ride.toRideUi(): RideUi = RideUi(
    id = id,
    formattedTimeRange = "${TimeFormatter.format(departureAt.toJavaInstant())} - ${TimeFormatter.format(arrivalAt.toJavaInstant())}",
    formattedDuration = durationMinutes.toDurationText(),
    // The API sends no currency; the mockups show dollars.
    formattedPrice = NumberFormat.getCurrencyInstance(Locale.US).format(price),
    busCompanyName = busCompanyName,
    busTypeLabel = busType.toUiText(),
)

private fun Int.toDurationText(): String {
    val hours = this / 60
    val minutes = this % 60
    return when {
        hours == 0 -> "${minutes}m"
        minutes == 0 -> "${hours}h"
        else -> "${hours}h ${minutes}m"
    }
}
