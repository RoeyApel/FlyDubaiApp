package roey.apel.flydubaiapp.feature.booking.data.mapper

import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test
import roey.apel.flydubaiapp.core.data.remote.model.BusCompanyDto
import roey.apel.flydubaiapp.core.data.remote.model.BusDto
import roey.apel.flydubaiapp.core.data.remote.model.CityDto
import roey.apel.flydubaiapp.core.data.remote.model.RideDto
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.feature.booking.data.remote.model.BookingDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.PaymentDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.SeatDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.SeatMapDto
import roey.apel.flydubaiapp.feature.booking.data.remote.model.TakenSeatDto
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.TestBooking

class BookingMappersTest {

    @Test
    fun `seat map becomes a full grid with taken seats marked`() {
        val dto = SeatMapDto(
            rows = 2,
            columns = 4,
            busType = "AC_SEATER_2_2",
            taken = listOf(
                TakenSeatDto(row = 1, column = 2, isMine = false),
                TakenSeatDto(row = 2, column = 4, isMine = true),
            ),
        )

        val seatMap = dto.toSeatMap()

        assertEquals(2, seatMap.rows)
        assertEquals(4, seatMap.columns)
        assertEquals(BusType.AC_SEATER_2_2, seatMap.busType)
        assertEquals(8, seatMap.seats.size)
        assertEquals(Seat(1, 1, SeatStatus.AVAILABLE), seatMap.seats.first())
        assertEquals(SeatStatus.BOOKED, seatMap.seats.single { it.row == 1 && it.column == 2 }.status)
        assertEquals(SeatStatus.MINE, seatMap.seats.single { it.row == 2 && it.column == 4 }.status)
        assertEquals(6, seatMap.seats.count { it.status == SeatStatus.AVAILABLE })
    }

    @Test
    fun `booking dto maps ride, seat and payment`() {
        val dto = BookingDto(
            id = 12,
            seat = SeatDto(row = 1, column = 3),
            ride = RideDto(
                id = 7,
                origin = CityDto(1, "Tel Aviv"),
                destination = CityDto(2, "Jerusalem"),
                departureAt = "2026-12-02T09:00:00.000Z",
                arrivalAt = "2026-12-02T10:00:00.000Z",
                durationMinutes = 60,
                price = "33.50",
                bus = BusDto(id = 2, type = "AC_SLEEPER_2_2", company = BusCompanyDto(id = 1, name = "Egged")),
            ),
            payment = PaymentDto(
                transactionNumber = "TXN-8F3K2Q9D",
                amount = "33.50",
                cardLast4 = "4242",
                paidAt = "2026-12-01T10:00:00.000Z",
            ),
            createdAt = "2026-12-01T10:00:00.000Z",
        )

        assertEquals(TestBooking, dto.toBooking())
    }

    @Test
    fun `payment card maps to the request card`() {
        val card = PaymentCard(number = "4242424242424242", holderName = "Roey", expiryMonth = 12, expiryYear = 2028, cvv = "123")

        val dto = card.toCardDto()

        assertEquals("4242424242424242", dto.number)
        assertEquals("Roey", dto.holderName)
        assertEquals(12, dto.expiryMonth)
        assertEquals(2028, dto.expiryYear)
        assertEquals("123", dto.cvv)
    }

    @Test
    fun `booking survives a round trip through Room`() {
        val entity = TestBooking.toBookingEntity(userId = 5)
        val roundTripped = entity.toBooking()

        assertEquals(5, entity.userId)
        assertEquals(TestBooking, roundTripped)
        assertEquals(Instant.parse("2026-12-02T09:00:00Z"), roundTripped.departureAt)
    }
}
