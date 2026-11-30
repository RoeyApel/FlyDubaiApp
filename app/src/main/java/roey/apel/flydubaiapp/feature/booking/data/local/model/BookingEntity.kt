package roey.apel.flydubaiapp.feature.booking.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A purchased trip, holding only what the confirmation and history screens show. `id` is the server booking id. */
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: Int,
    /** The account that bought the trip, so each user only sees their own history. */
    val userId: Int,
    val originCityName: String,
    val destinationCityName: String,
    val departureAtEpochMillis: Long,
    val arrivalAtEpochMillis: Long,
    val busCompanyName: String,
    val seatRow: Int,
    val seatColumn: Int,
    val amountPaid: String,
    val cardLast4: String,
    val transactionNumber: String,
)
