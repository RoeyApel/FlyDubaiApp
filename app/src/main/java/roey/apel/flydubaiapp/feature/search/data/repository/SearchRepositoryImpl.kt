package roey.apel.flydubaiapp.feature.search.data.repository

import java.time.LocalDate
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.data.mapper.toCity
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.map
import roey.apel.flydubaiapp.feature.search.data.mapper.toRideSearchResult
import roey.apel.flydubaiapp.feature.search.data.remote.api.SearchApi
import roey.apel.flydubaiapp.feature.search.domain.model.RideSearchResult
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository

@Single(binds = [SearchRepository::class])
class SearchRepositoryImpl(
    private val searchApi: SearchApi,
) : SearchRepository {

    override suspend fun getCities(): Result<List<City>, DataError.Network> =
        searchApi.getCities().map { cities -> cities.map { it.toCity() } }

    override suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<RideSearchResult, DataError.Network> = searchApi.searchRides(
        originCityId = originCityId,
        destinationCityId = destinationCityId,
        // LocalDate.toString() is ISO yyyy-MM-dd, the format GET /rides expects.
        date = date.toString(),
    ).map { it.toRideSearchResult() }
}
