package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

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
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.FakeBookingRepository
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmationViewModelTest {

    private val route = BookingRoute.Confirmation(bookingId = 12)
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
    fun `shows the saved booking's payment details`() {
        val state = ConfirmationViewModel(route, repository).state.value

        assertEquals("TXN-8F3K2Q9D", state.transactionNumber)
        assertEquals("$33.50", state.formattedAmountPaid)
        assertEquals("4242", state.cardLast4)
        assertFalse(state.isLoading)
        assertFalse(state.hasLoadFailed)
    }

    @Test
    fun `a missing booking is flagged instead of showing details`() {
        repository.bookingResult = Result.Error(DataError.Local.NOT_FOUND)
        val viewModel = ConfirmationViewModel(route, repository)

        assertTrue(viewModel.state.value.hasLoadFailed)
        assertFalse(viewModel.state.value.isLoading)
    }
}
