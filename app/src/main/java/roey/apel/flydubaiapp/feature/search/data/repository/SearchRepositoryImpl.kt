package roey.apel.flydubaiapp.feature.search.data.repository

import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.util.DataError
import roey.apel.flydubaiapp.core.util.Result
import roey.apel.flydubaiapp.feature.search.data.remote.api.SearchApi
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository
import java.time.LocalDate

@Single(binds = [SearchRepository::class])
class SearchRepositoryImpl(
    private val searchApi: SearchApi,
) : SearchRepository {

    override suspend fun getCities(): Result<List<City>, DataError.Network> =
        TODO("searchApi.getCities().map { it.map(CityDto::toCity) }")

    override suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<List<Ride>, DataError.Network> =
        TODO("searchApi.searchRides(...).map { it.rides.map(RideDto::toRide) }")
}
