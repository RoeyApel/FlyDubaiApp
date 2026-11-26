package roey.apel.flydubaiapp.feature.search.domain.repository

import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.util.DataError
import roey.apel.flydubaiapp.core.util.Result
import java.time.LocalDate

interface SearchRepository {
    suspend fun getCities(): Result<List<City>, DataError.Network>
    suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<List<Ride>, DataError.Network>
}
