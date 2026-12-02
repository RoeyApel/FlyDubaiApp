package roey.apel.flydubaiapp.feature.booking.presentation.util

import androidx.compose.ui.Modifier
import roey.apel.flydubaiapp.designsystem.modifier.testTag

// should go directly into the screen files, no reason to create a file for it
/** Test tags for the seat selection screen and the seat grid. */
object SeatSelectionTestTags {
    const val PREFIX = "seat_selection"
    const val BACK_BUTTON = "back_button"
    const val BUY_BUTTON = "buy_button"
    const val LOADING = "loading"
    const val ERROR = "error"
    const val RETRY_BUTTON = "retry_button"
    const val SEAT_MAP = "seat_map"
    fun seat(label: String) = "seat_$label"
}

fun Modifier.seatSelectionTag(tag: String?): Modifier = testTag(SeatSelectionTestTags.PREFIX, tag)

/** Test tags for the payment screen. */
object PaymentTestTags {
    const val PREFIX = "payment"
    const val BACK_BUTTON = "back_button"
    const val FULL_NAME_FIELD = "full_name_field"
    const val CARD_NUMBER_FIELD = "card_number_field"
    const val EXPIRY_FIELD = "expiry_field"
    const val CVV_FIELD = "cvv_field"
    const val PAY_BUTTON = "pay_button"
}

fun Modifier.paymentTag(tag: String?): Modifier = testTag(PaymentTestTags.PREFIX, tag)

/** Test tags for the confirmation screen. */
object ConfirmationTestTags {
    const val PREFIX = "confirmation"
    const val TITLE = "title"
    const val TRANSACTION_NUMBER = "transaction_number"
    const val AMOUNT_PAID = "amount_paid"
    const val BACK_TO_HOME_BUTTON = "back_to_home_button"
    const val VIEW_TRIPS_BUTTON = "view_trips_button"
}

fun Modifier.confirmationTag(tag: String?): Modifier = testTag(ConfirmationTestTags.PREFIX, tag)
