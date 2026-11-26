package roey.apel.flydubaiapp.core.data.mapper

import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.data.remote.model.RideDto
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride

fun CityDto.toCity(): City = City(id = id, name = name)

fun RideDto.toRide(): Ride = TODO("Map RideDto to Ride (parse dates with Instant.parse, price with toBigDecimal)")
