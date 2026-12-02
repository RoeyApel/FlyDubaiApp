package roey.apel.flydubaiapp.core.presentation.util

import java.text.NumberFormat
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

// avoid throwing stuff in util folder at all costs, this is a perfect fit to go in mappers

// Times and dates are shown in UTC, the same zone the backend uses for the search day.
private val TimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(ZoneOffset.UTC)

private val DateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withZone(ZoneOffset.UTC)

fun formatTimeRange(departureAt: Instant, arrivalAt: Instant): String =
    "${TimeFormatter.format(departureAt.toJavaInstant())} - ${TimeFormatter.format(arrivalAt.toJavaInstant())}"

fun formatDate(instant: Instant): String = DateFormatter.format(instant.toJavaInstant())

/** The API sends no currency; the mockups show dollars. */
fun formatPrice(price: Double): String = NumberFormat.getCurrencyInstance(Locale.US).format(price)

fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return when {
        hours == 0 -> "${remainingMinutes}m"
        remainingMinutes == 0 -> "${hours}h"
        else -> "${hours}h ${remainingMinutes}m"
    }
}
