package roey.apel.flydubaiapp.feature.booking.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import roey.apel.flydubaiapp.feature.booking.data.local.model.BookingEntity

@Dao
interface BookingDao {

    @Upsert
    suspend fun upsert(booking: BookingEntity)

    @Query("SELECT * FROM bookings ORDER BY departureAtEpochMillis DESC")
    fun observeAll(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    suspend fun getById(bookingId: Int): BookingEntity?
}
