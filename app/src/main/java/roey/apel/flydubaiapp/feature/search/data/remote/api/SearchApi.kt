package roey.apel.flydubaiapp.feature.search.data.remote.api

import io.ktor.client.HttpClient
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.data.remote.api.get
import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.search.data.remote.model.RideSearchResponseDto

@Single
class SearchApi(
    private val httpClient: HttpClient,
) {
    suspend fun getCities(): Result<List<CityDto>, DataError.Network> =
        httpClient.get(route = "/cities")

    /** [date] is ISO `yyyy-MM-dd`. */
    suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: String,
    ): Result<RideSearchResponseDto, DataError.Network> = httpClient.get(
        route = "/rides",
        queryParameters = mapOf(
            "originCityId" to originCityId,
            "destinationCityId" to destinationCityId,
            "date" to date,
        ),
    )
}
