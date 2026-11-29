package roey.apel.flydubaiapp.feature.booking.data.remote.api

import io.ktor.client.HttpClient
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.core.data.remote.api.get
import roey.apel.flydubaiapp.core.data.remote.api.post
import roey.apel.flydubaiapp.core.data.remote.model.RideDto
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.data.remote.model.BookingDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.CreateBookingRequestDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.SeatMapDto

@Single
class BookingApi(
    private val httpClient: HttpClient,
) {
    suspend fun getRide(rideId: Int): Result<RideDto, DataError.Network> =
        httpClient.get(route = "/rides/$rideId")

    suspend fun getSeatMap(rideId: Int): Result<SeatMapDto, DataError.Network> =
        httpClient.get(route = "/rides/$rideId/seats")

    suspend fun createBooking(request: CreateBookingRequestDto): Result<BookingDto, DataError.Network> =
        httpClient.post(route = "/bookings", body = request)
}
