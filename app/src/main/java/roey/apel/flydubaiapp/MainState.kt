package roey.apel.flydubaiapp

// TODO: usually it isn't handled this way, but if you do then you should move these to the presentation layer
data class MainState(
    val isCheckingSession: Boolean = true,
    val isLoggedIn: Boolean = false,
)
