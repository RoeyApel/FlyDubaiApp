package roey.apel.flydubaiapp.feature.booking.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import roey.apel.flydubaiapp.feature.booking.presentation.screen.ConfirmationRoot
import roey.apel.flydubaiapp.feature.booking.presentation.screen.PaymentRoot
import roey.apel.flydubaiapp.feature.booking.presentation.screen.SeatSelectionRoot

fun EntryProviderScope<NavKey>.bookingEntries(
    navigate: (NavKey) -> Unit,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    entry<BookingRoute.SeatSelection> { route ->
        SeatSelectionRoot(
            route = route,
            onNavigateToPayment = { rideId, seatRow, seatColumn ->
                navigate(BookingRoute.Payment(rideId, seatRow, seatColumn))
            },
            onBack = onBack,
        )
    }
    entry<BookingRoute.Payment> { route ->
        PaymentRoot(
            route = route,
            onNavigateToConfirmation = { bookingId -> navigate(BookingRoute.Confirmation(bookingId)) },
            onBack = onBack,
        )
    }
    entry<BookingRoute.Confirmation> { route ->
        ConfirmationRoot(
            route = route,
            onBackToHome = onBackToHome,
            onNavigateToHistory = onNavigateToHistory,
        )
    }
}
