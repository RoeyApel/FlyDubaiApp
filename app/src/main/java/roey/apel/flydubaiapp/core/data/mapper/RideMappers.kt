package roey.apel.flydubaiapp.core.data.mapper

import kotlin.time.Instant
import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.data.remote.model.RideDto
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride

// better to name these .toDomain()
fun CityDto.toCity(): City = City(id = id, name = name)

fun RideDto.toRide(): Ride = Ride(
    id = id,
    origin = origin.toCity(),
    destination = destination.toCity(),
    departureAt = Instant.parse(departureAt),
    arrivalAt = Instant.parse(arrivalAt),
    durationMinutes = durationMinutes,
    price = price.toDouble(),
    busCompanyName = bus.company.name,
    busType = BusType.valueOf(bus.type),
)
