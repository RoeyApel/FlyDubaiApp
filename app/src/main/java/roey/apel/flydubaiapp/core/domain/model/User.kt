package roey.apel.flydubaiapp.core.domain.model

/** The signed-in user, as returned by the backend at login or registration. */
data class User(
    val id: Int,
    val name: String,
    val email: String,
)
