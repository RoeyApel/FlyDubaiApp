package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.core.presentation.util.formatPrice
import roey.apel.flydubaiapp.feature.booking.domain.repository.BookingRepository
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute

/** Read-only: the screen only shows the saved payment, and its two buttons just navigate, so it has no actions or events. */
@KoinViewModel
class ConfirmationViewModel(
    @InjectedParam private val route: BookingRoute.Confirmation,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ConfirmationState(isLoading = true))
    val state: StateFlow<ConfirmationState> = _state.asStateFlow()

    init {
        loadBooking()
    }

    /** The purchase is already saved in Room, so this reads it from there rather than asking the backend again. */
    private fun loadBooking() {
        viewModelScope.launch {
            when (val result = bookingRepository.getBooking(route.bookingId)) {
                is Result.Success -> _state.update {
                    it.copy(
                        transactionNumber = result.data.transactionNumber,
                        formattedAmountPaid = formatPrice(result.data.amountPaid),
                        cardLast4 = result.data.cardLast4,
                        isLoading = false,
                    )
                }
                // The payment itself went through, so the screen still shows success without the details.
                is Result.Error -> _state.update { it.copy(isLoading = false, hasLoadFailed = true) }
            }
        }
    }
}
