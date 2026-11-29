package roey.apel.flydubaiapp.feature.booking.domain.model

enum class SeatStatus {
    AVAILABLE,

    /** Taken by another passenger. */
    BOOKED,

    /** Bought by the signed-in user. */
    MINE,
}
