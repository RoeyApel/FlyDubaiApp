package roey.apel.flydubaiapp.feature.history.presentation.mapper

import roey.apel.flydubaiapp.core.presentation.util.formatDate
import roey.apel.flydubaiapp.core.presentation.util.formatPrice
import roey.apel.flydubaiapp.core.presentation.util.formatTimeRange
import roey.apel.flydubaiapp.feature.booking.domain.model.Booking
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toLabel
import roey.apel.flydubaiapp.feature.history.presentation.model.TripUi

fun Booking.toTripUi(): TripUi = TripUi(
    id = id,
    route = "$originCityName → $destinationCityName",
    formattedDate = formatDate(departureAt),
    formattedTimeRange = formatTimeRange(departureAt, arrivalAt),
    busCompanyName = busCompanyName,
    seatLabel = seat.toLabel(),
    formattedAmountPaid = formatPrice(amountPaid),
    transactionNumber = transactionNumber,
)
