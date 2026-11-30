package roey.apel.flydubaiapp.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.feature.booking.data.local.model.BookingEntity

/** App-wide Room database. Each feature's entities and DAOs are registered here. */
@Database(
    entities = [BookingEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class FlyDubaiDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao

    companion object {
        /**
         * Bookings now belong to a user. Rows saved before this had no owner, so they can't be
         * attributed to anyone and are dropped rather than shown to whoever signs in next.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM bookings")
                db.execSQL("ALTER TABLE bookings ADD COLUMN userId INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
