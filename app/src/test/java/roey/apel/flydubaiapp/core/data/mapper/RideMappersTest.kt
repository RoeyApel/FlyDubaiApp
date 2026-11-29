package roey.apel.flydubaiapp.core.data.mapper

import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test
import roey.apel.flydubaiapp.core.data.remote.model.BusCompanyDto
import roey.apel.flydubaiapp.core.data.remote.model.BusDto
import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.data.remote.model.RideDto
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.core.domain.model.City

class RideMappersTest {

    private val dto = RideDto(
        id = 7,
        origin = CityDto(1, "Pune"),
        destination = CityDto(2, "Mumbai"),
        departureAt = "2026-12-02T09:00:00.000Z",
        arrivalAt = "2026-12-02T12:30:00.000Z",
        durationMinutes = 210,
        price = "600.00",
        bus = BusDto(id = 3, type = "AC_SLEEPER_2_2", company = BusCompanyDto(id = 4, name = "Expo bus service")),
    )

    @Test
    fun `maps every ride field`() {
        val ride = dto.toRide()

        assertEquals(7, ride.id)
        assertEquals(City(1, "Pune"), ride.origin)
        assertEquals(City(2, "Mumbai"), ride.destination)
        assertEquals(Instant.parse("2026-12-02T09:00:00Z"), ride.departureAt)
        assertEquals(Instant.parse("2026-12-02T12:30:00Z"), ride.arrivalAt)
        assertEquals(210, ride.durationMinutes)
        assertEquals(600.0, ride.price, 0.0)
        assertEquals("Expo bus service", ride.busCompanyName)
        assertEquals(BusType.AC_SLEEPER_2_2, ride.busType)
    }
}
