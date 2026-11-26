package roey.apel.flydubaiapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.feature.booking.data.local.model.BookingEntity

/** App-wide Room database. Each feature's entities and DAOs are registered here. */
@Database(
    entities = [BookingEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class FlyDubaiDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
}
