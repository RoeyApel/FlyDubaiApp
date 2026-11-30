package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.FakeBookingRepository
import roey.apel.flydubaiapp.feature.booking.TestSeatMap
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUi
import roey.apel.flydubaiapp.feature.booking.presentation.model.SeatUiStatus
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@OptIn(ExperimentalCoroutinesApi::class)
class SeatSelectionViewModelTest {

    private val route = BookingRoute.SeatSelection(rideId = 7)
    private lateinit var repository: FakeBookingRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeBookingRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = SeatSelectionViewModel(route, repository)

    private fun SeatSelectionState.seat(label: String): SeatUi = seats.flatten().single { it.label == label }

    @Test
    fun `loads the ride summary and the seat grid`() {
        val state = viewModel().state.value

        assertEquals("Tel Aviv", state.ride?.originCityName)
        assertEquals("$33.50", state.ride?.formattedPrice)
        assertEquals(2, state.seats.size)
        assertEquals(4, state.seats.first().size)
        assertEquals(SeatUiStatus.BOOKED, state.seat("1B").status)
        assertEquals(SeatUiStatus.MINE, state.seat("2D").status)
        assertEquals(SeatUiStatus.AVAILABLE, state.seat("1A").status)
        assertFalse(state.isLoading)
        assertFalse(state.canBuy)
    }

    @Test
    fun `tapping a free seat selects it and moves the selection`() {
        val viewModel = viewModel()

        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(1, 1, SeatStatus.AVAILABLE)))
        assertEquals(SeatUiStatus.SELECTED, viewModel.state.value.seat("1A").status)
        assertTrue(viewModel.state.value.canBuy)

        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(2, 2, SeatStatus.AVAILABLE)))
        assertEquals(SeatUiStatus.AVAILABLE, viewModel.state.value.seat("1A").status)
        assertEquals(SeatUiStatus.SELECTED, viewModel.state.value.seat("2B").status)
    }

    @Test
    fun `tapping the selected seat again clears the selection`() {
        val viewModel = viewModel()
        val seat = Seat(1, 1, SeatStatus.AVAILABLE)

        viewModel.onAction(SeatSelectionAction.OnSeatClick(seat))
        viewModel.onAction(SeatSelectionAction.OnSeatClick(seat))

        assertNull(viewModel.state.value.selectedSeat)
        assertFalse(viewModel.state.value.canBuy)
    }

    @Test
    fun `booked and own seats cannot be selected`() {
        val viewModel = viewModel()

        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(1, 2, SeatStatus.BOOKED)))
        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(2, 4, SeatStatus.MINE)))

        assertNull(viewModel.state.value.selectedSeat)
    }

    @Test
    fun `buy navigates to payment with the selected seat`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(2, 3, SeatStatus.AVAILABLE)))

        viewModel.onAction(SeatSelectionAction.OnBuyClick)

        assertEquals(
            SeatSelectionEvent.NavigateToPayment(rideId = 7, seatRow = 2, seatColumn = 3),
            viewModel.events.first(),
        )
    }

    @Test
    fun `buy without a selected seat does nothing`() {
        val viewModel = viewModel()

        viewModel.onAction(SeatSelectionAction.OnBuyClick)

        assertNull(viewModel.state.value.selectedSeat)
    }

    /** [TestSeatMap] with one more seat bought by someone else. */
    private fun seatMapWithBooked(row: Int, column: Int) = TestSeatMap.copy(
        seats = TestSeatMap.seats.map {
            if (it.row == row && it.column == column) it.copy(status = SeatStatus.BOOKED) else it
        },
    )

    @Test
    fun `coming back to the screen shows seats booked in the meantime and keeps a still-free selection`() {
        val viewModel = viewModel()
        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(1, 1, SeatStatus.AVAILABLE)))
        repository.seatMap = Result.Success(seatMapWithBooked(row = 2, column = 3))

        viewModel.onAction(SeatSelectionAction.OnScreenResume)

        assertEquals(SeatUiStatus.BOOKED, viewModel.state.value.seat("2C").status)
        assertEquals(SeatUiStatus.SELECTED, viewModel.state.value.seat("1A").status)
        assertTrue(viewModel.state.value.canBuy)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `a selected seat taken in the meantime is unselected and the user is told`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(2, 3, SeatStatus.AVAILABLE)))
        repository.seatMap = Result.Success(seatMapWithBooked(row = 2, column = 3))

        viewModel.onAction(SeatSelectionAction.OnScreenResume)

        assertTrue(viewModel.events.first() is SeatSelectionEvent.ShowError)
        assertNull(viewModel.state.value.selectedSeat)
        assertEquals(SeatUiStatus.BOOKED, viewModel.state.value.seat("2C").status)
        assertFalse(viewModel.state.value.canBuy)
    }

    @Test
    fun `a failed refresh keeps the current seat map`() {
        val viewModel = viewModel()
        viewModel.onAction(SeatSelectionAction.OnSeatClick(Seat(1, 1, SeatStatus.AVAILABLE)))
        repository.seatMap = Result.Error(DataError.Network.NO_INTERNET)

        viewModel.onAction(SeatSelectionAction.OnScreenResume)

        assertFalse(viewModel.state.value.hasLoadFailed)
        assertEquals(SeatUiStatus.SELECTED, viewModel.state.value.seat("1A").status)
    }

    @Test
    fun `failed load flags the error and retry recovers`() {
        repository.seatMap = Result.Error(DataError.Network.NO_INTERNET)
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.hasLoadFailed)
        assertFalse(viewModel.state.value.isLoading)

        repository.seatMap = Result.Success(TestSeatMap)
        viewModel.onAction(SeatSelectionAction.OnRetryClick)

        assertFalse(viewModel.state.value.hasLoadFailed)
        assertEquals(2, viewModel.state.value.seats.size)
    }
}
