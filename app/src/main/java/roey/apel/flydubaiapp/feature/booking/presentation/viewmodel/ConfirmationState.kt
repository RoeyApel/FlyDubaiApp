package roey.apel.flydubaiapp.feature.booking.presentation.viewmodel

data class ConfirmationState(
    val transactionNumber: String = "",
    val formattedAmountPaid: String = "",
    val cardLast4: String = "",
    val isLoading: Boolean = false,
    val hasLoadFailed: Boolean = false,
)
