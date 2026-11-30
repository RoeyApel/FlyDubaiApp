package roey.apel.flydubaiapp.designsystem.theme

import androidx.compose.ui.graphics.Color

/** Brand colors from the design mockups. */
object FlyDubaiColors {
    val Purple = Color(0xFF5B2EBC)
    val PurpleLight = Color(0xFF8A3FFC)
    val Orange = Color(0xFFF5A623)
    val SeatBooked = Color(0xFFDCD3F0)
    val SeatAvailable = Color(0xFFEAEAEA)
    val SuccessGreen = Color(0xFF2EBD85)

    /** The seat being picked right now. */
    val SeatSelected = Orange

    /** A seat the user already bought: green like the payment success screen. */
    val SeatMine = SuccessGreen
}
