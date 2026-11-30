package roey.apel.flydubaiapp.feature.search.presentation.mapper

import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.core.presentation.util.formatDuration
import roey.apel.flydubaiapp.core.presentation.util.formatPrice
import roey.apel.flydubaiapp.core.presentation.util.formatTimeRange
import roey.apel.flydubaiapp.feature.search.presentation.model.RideUi

fun Ride.toRideUi(): RideUi = RideUi(
    id = id,
    formattedTimeRange = formatTimeRange(departureAt, arrivalAt),
    formattedDuration = formatDuration(durationMinutes),
    formattedPrice = formatPrice(price),
    busCompanyName = busCompanyName,
    busTypeLabel = busType.toUiText(),
)
