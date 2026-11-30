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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.FakeBookingRepository
import roey.apel.flydubaiapp.feature.booking.TestBooking
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.domain.usecase.PaymentCardValidator
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentViewModelTest {

    private val route = BookingRoute.Payment(rideId = 7, seatRow = 1, seatColumn = 3)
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

    private fun viewModel() = PaymentViewModel(route, repository, PaymentCardValidator())

    /** Fills in a card that passes every check. The expiry is far in the future so the test never goes stale. */
    private fun PaymentViewModel.fillValidCard() {
        onAction(PaymentAction.OnFullNameChange("  Roey Apel "))
        onAction(PaymentAction.OnCardNumberChange("4242424242424242"))
        onAction(PaymentAction.OnExpiryChange("1299"))
        onAction(PaymentAction.OnCvvChange("123"))
    }

    @Test
    fun `starts with the seat label, the loaded price and nothing payable`() {
        val state = viewModel().state.value

        assertEquals("1C", state.seatLabel)
        assertEquals("$33.50", state.formattedPrice)
        assertFalse(state.canPay)
    }

    @Test
    fun `card fields keep digits only and respect their length limits`() {
        val viewModel = viewModel()

        viewModel.onAction(PaymentAction.OnCardNumberChange("4242-4242 4242 4242 4242 99"))
        viewModel.onAction(PaymentAction.OnExpiryChange("12/99x"))
        viewModel.onAction(PaymentAction.OnCvvChange("12a345"))

        assertEquals("4242424242424242", viewModel.state.value.cardNumber)
        assertEquals("1299", viewModel.state.value.expiry)
        assertEquals("1234", viewModel.state.value.cvv)
    }

    @Test
    fun `a complete valid card can be paid`() {
        val viewModel = viewModel()

        viewModel.fillValidCard()

        assertTrue(viewModel.state.value.canPay)
    }

    @Test
    fun `errors only appear for fields the user has left`() {
        val viewModel = viewModel()
        viewModel.onAction(PaymentAction.OnCardNumberChange("4242"))
        viewModel.onAction(PaymentAction.OnCvvChange("1"))
        assertNull(viewModel.state.value.cardNumberError)
        assertNull(viewModel.state.value.cvvError)

        viewModel.onAction(PaymentAction.OnCardNumberFocusLost)

        assertNotNull(viewModel.state.value.cardNumberError)
        assertNull(viewModel.state.value.cvvError)
        assertFalse(viewModel.state.value.canPay)
    }

    @Test
    fun `an unfinished expiry is invalid`() {
        val viewModel = viewModel()

        viewModel.onAction(PaymentAction.OnExpiryChange("12"))
        viewModel.onAction(PaymentAction.OnExpiryFocusLost)

        assertNotNull(viewModel.state.value.expiryError)
    }

    @Test
    fun `paying sends the trimmed card for the chosen seat and goes to confirmation`() = runTest {
        val viewModel = viewModel()
        viewModel.fillValidCard()

        viewModel.onAction(PaymentAction.OnPayClick)

        assertEquals(7, repository.purchasedRideId)
        assertEquals(1, repository.purchasedSeat?.row)
        assertEquals(3, repository.purchasedSeat?.column)
        assertEquals(SeatStatus.AVAILABLE, repository.purchasedSeat?.status)
        val card = repository.purchasedCard
        assertEquals("Roey Apel", card?.holderName)
        assertEquals("4242424242424242", card?.number)
        assertEquals(12, card?.expiryMonth)
        assertEquals(2099, card?.expiryYear)
        assertEquals("123", card?.cvv)
        assertEquals(PaymentEvent.NavigateToConfirmation(TestBooking.id), viewModel.events.first())
        assertFalse(viewModel.state.value.isPaying)
    }

    @Test
    fun `an invalid card is never sent`() {
        val viewModel = viewModel()
        viewModel.onAction(PaymentAction.OnCardNumberChange("1234"))

        viewModel.onAction(PaymentAction.OnPayClick)

        assertNull(repository.purchasedCard)
    }

    @Test
    fun `a failed payment shows an error and lets the user try again`() = runTest {
        repository.purchaseResult = Result.Error(DataError.Network.CONFLICT)
        val viewModel = viewModel()
        viewModel.fillValidCard()

        viewModel.onAction(PaymentAction.OnPayClick)

        assertTrue(viewModel.events.first() is PaymentEvent.ShowError)
        assertFalse(viewModel.state.value.isPaying)
        assertTrue(viewModel.state.value.canPay)
    }

}
