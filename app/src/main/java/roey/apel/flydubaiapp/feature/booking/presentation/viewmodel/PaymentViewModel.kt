package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.domain.util.errorOrNull
import roey.apel.flydubaiapp.core.presentation.mapper.toUiText
import roey.apel.flydubaiapp.core.presentation.util.formatPrice
import roey.apel.flydubaiapp.feature.booking.domain.model.PaymentCard
import roey.apel.flydubaiapp.feature.booking.domain.model.Seat
import roey.apel.flydubaiapp.feature.booking.domain.model.SeatStatus
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.booking.domain.usecase.PaymentCardValidator
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toLabel
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toPaymentUiText
import roey.apel.flydubaiapp.feature.booking.presentation.mapper.toUiText
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@KoinViewModel
class PaymentViewModel(
    @InjectedParam private val route: BookingRoute.Payment,
    private val bookingRepository: BookingRepository,
    private val paymentCardValidator: PaymentCardValidator,
) : ViewModel() {

    private val seat = Seat(row = route.seatRow, column = route.seatColumn, status = SeatStatus.AVAILABLE)

    private val touchedFields = mutableSetOf<Field>()

    // Card details are deliberately never saved: SavedStateHandle data outlives the process.
    private val _state = MutableStateFlow(PaymentState(seatLabel = seat.toLabel()).validated())
    val state: StateFlow<PaymentState> = _state.asStateFlow()

    private val _events = Channel<PaymentEvent>()
    val events: Flow<PaymentEvent> = _events.receiveAsFlow()

    init {
        loadPrice()
    }

    fun onAction(action: PaymentAction) {
        when (action) {
            is PaymentAction.OnFullNameChange -> updateForm { it.copy(fullName = action.fullName) }
            is PaymentAction.OnCardNumberChange -> updateForm {
                it.copy(cardNumber = action.cardNumber.digitsOnly(MAX_CARD_NUMBER_LENGTH))
            }
            is PaymentAction.OnExpiryChange -> updateForm {
                it.copy(expiry = action.expiry.digitsOnly(EXPIRY_LENGTH))
            }
            is PaymentAction.OnCvvChange -> updateForm { it.copy(cvv = action.cvv.digitsOnly(MAX_CVV_LENGTH)) }
            PaymentAction.OnFullNameFocusLost -> markTouched(Field.FULL_NAME)
            PaymentAction.OnCardNumberFocusLost -> markTouched(Field.CARD_NUMBER)
            PaymentAction.OnExpiryFocusLost -> markTouched(Field.EXPIRY)
            PaymentAction.OnCvvFocusLost -> markTouched(Field.CVV)
            PaymentAction.OnPayClick -> pay()
        }
    }

    /** The price comes from the backend; paying does not depend on it, so a failure only shows a message. */
    private fun loadPrice() {
        viewModelScope.launch {
            when (val result = bookingRepository.getRide(route.rideId)) {
                is Result.Success -> _state.update { it.copy(formattedPrice = formatPrice(result.data.price)) }
                is Result.Error -> _events.send(PaymentEvent.ShowError(result.error.toUiText()))
            }
        }
    }

    private fun pay() {
        val form = _state.value
        if (!form.canPay || form.isPaying) return

        viewModelScope.launch {
            _state.update { it.copy(isPaying = true) }
            val result = bookingRepository.purchaseSeat(route.rideId, seat, form.toPaymentCard())
            // Clear the paying flag before sending: send() suspends until the UI collects the event.
            _state.update { it.copy(isPaying = false) }
            when (result) {
                is Result.Success -> _events.send(PaymentEvent.NavigateToConfirmation(result.data.id))
                is Result.Error -> _events.send(PaymentEvent.ShowError(result.error.toPaymentUiText()))
            }
        }
    }

    private fun markTouched(field: Field) {
        touchedFields += field
        updateForm { it }
    }

    private fun updateForm(transform: (PaymentState) -> PaymentState) {
        _state.update { transform(it).validated() }
    }

    private fun PaymentState.validated(): PaymentState {
        val fullNameError = paymentCardValidator.validateHolderName(fullName).errorOrNull()
        val cardNumberError = paymentCardValidator.validateNumber(cardNumber).errorOrNull()
        val expiryError = paymentCardValidator.validateExpiry(expiryMonth(), expiryYear()).errorOrNull()
        val cvvError = paymentCardValidator.validateCvv(cvv).errorOrNull()
        return copy(
            fullNameError = fullNameError?.takeIf { Field.FULL_NAME in touchedFields }?.toUiText(),
            cardNumberError = cardNumberError?.takeIf { Field.CARD_NUMBER in touchedFields }?.toUiText(),
            expiryError = expiryError?.takeIf { Field.EXPIRY in touchedFields }?.toUiText(),
            cvvError = cvvError?.takeIf { Field.CVV in touchedFields }?.toUiText(),
            canPay = fullNameError == null && cardNumberError == null && expiryError == null && cvvError == null,
        )
    }

    // An unfinished expiry reads as 0, which the validator rejects as an invalid expiry.
    private fun PaymentState.expiryMonth(): Int = expiry.take(MONTH_LENGTH).toIntOrNull() ?: 0

    private fun PaymentState.expiryYear(): Int =
        expiry.drop(MONTH_LENGTH).takeIf { it.length == YEAR_LENGTH }?.toIntOrNull()?.let { YEAR_BASE + it } ?: 0

    private fun PaymentState.toPaymentCard(): PaymentCard = PaymentCard(
        number = cardNumber,
        holderName = fullName.trim(),
        expiryMonth = expiryMonth(),
        expiryYear = expiryYear(),
        cvv = cvv,
    )

    private fun String.digitsOnly(maxLength: Int): String = filter(Char::isDigit).take(maxLength)

    private enum class Field { FULL_NAME, CARD_NUMBER, EXPIRY, CVV }

    private companion object {
        const val MAX_CARD_NUMBER_LENGTH = 16
        const val MAX_CVV_LENGTH = 4
        const val MONTH_LENGTH = 2
        const val YEAR_LENGTH = 2
        const val EXPIRY_LENGTH = MONTH_LENGTH + YEAR_LENGTH
        const val YEAR_BASE = 2000
    }
}
