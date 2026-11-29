package roey.apel.flydubaiapp.feature.search.domain.repository

import java.time.LocalDate
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.search.domain.model.RideSearchResult

interface SearchRepository {
    suspend fun getCities(): Result<List<City>, DataError.Network>
    suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<RideSearchResult, DataError.Network>
}
