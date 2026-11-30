package roey.apel.flydubaiapp.feature.history.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import roey.apel.flydubaiapp.feature.booking.FakeBookingRepository
import roey.apel.flydubaiapp.feature.booking.TestBooking

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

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

    @Test
    fun `no bookings is an empty state, not a loading one`() {
        val state = HistoryViewModel(repository).state.value

        assertTrue(state.isEmpty)
        assertFalse(state.isLoading)
    }

    @Test
    fun `saved bookings become trip cards`() {
        repository.bookings.value = listOf(TestBooking)

        val trip = HistoryViewModel(repository).state.value.trips.single()

        assertEquals(TestBooking.id, trip.id)
        assertEquals("Tel Aviv → Jerusalem", trip.route)
        assertEquals("1C", trip.seatLabel)
        assertEquals("$33.50", trip.formattedAmountPaid)
        assertEquals("TXN-8F3K2Q9D", trip.transactionNumber)
    }

    @Test
    fun `a new purchase appears without reopening the screen`() {
        val viewModel = HistoryViewModel(repository)
        assertTrue(viewModel.state.value.trips.isEmpty())

        repository.bookings.value = listOf(TestBooking)

        assertEquals(1, viewModel.state.value.trips.size)
    }

}
