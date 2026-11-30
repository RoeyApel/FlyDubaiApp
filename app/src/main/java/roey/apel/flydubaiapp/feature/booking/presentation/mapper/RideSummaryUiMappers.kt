package roey.apel.flydubaiapp.feature.booking.presentation.mapper

import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.core.presentation.util.formatDate
import roey.apel.flydubaiapp.core.presentation.util.formatDuration
import roey.apel.flydubaiapp.core.presentation.util.formatPrice
import roey.apel.flydubaiapp.core.presentation.util.formatTimeRange
import roey.apel.flydubaiapp.feature.booking.presentation.model.RideSummaryUi

fun Ride.toRideSummaryUi(): RideSummaryUi = RideSummaryUi(
    originCityName = origin.name,
    destinationCityName = destination.name,
    formattedDate = formatDate(departureAt),
    formattedTimeRange = formatTimeRange(departureAt, arrivalAt),
    busCompanyName = busCompanyName,
    busTypeLabel = busType.toUiText(),
    formattedPrice = formatPrice(price),
    formattedDuration = formatDuration(durationMinutes),
)
