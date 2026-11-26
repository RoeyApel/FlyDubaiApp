package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

@KoinViewModel
class PaymentViewModel(
    @InjectedParam private val route: BookingRoute.Payment,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PaymentState())
    val state: StateFlow<PaymentState> = _state.asStateFlow()

    private val _events = Channel<PaymentEvent>()
    val events: Flow<PaymentEvent> = _events.receiveAsFlow()

    fun onAction(action: PaymentAction) {
        when (action) {
            is PaymentAction.OnFullNameChange -> TODO("Handle OnFullNameChange")
            is PaymentAction.OnCardNumberChange -> TODO("Handle OnCardNumberChange")
            is PaymentAction.OnExpiryChange -> TODO("Handle OnExpiryChange")
            is PaymentAction.OnCvvChange -> TODO("Handle OnCvvChange")
            PaymentAction.OnPayClick -> TODO("Handle OnPayClick")
            PaymentAction.OnBackClick -> TODO("Handle OnBackClick")
        }
    }
}
