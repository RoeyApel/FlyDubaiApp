package roey.apel.flydubaiapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.core.data.local.FlyDubaiDatabase
import roey.apel.flydubaiapp.core.data.remote.api.HttpClientFactory
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/** Scans `core` for annotated classes and provides the third-party types that can't be annotated. */
@Module
@ComponentScan("roey.apel.flydubaiapp.core")
class CoreModule {

    @Single
    fun httpClient(sessionStorage: SessionStorage): HttpClient =
        HttpClientFactory.create(engine = OkHttp.create(), sessionStorage = sessionStorage)

    @Single
    fun sessionDataStore(context: Context): DataStore<Preferences> = context.sessionDataStore

    @Single
    fun database(context: Context): FlyDubaiDatabase =
        Room.databaseBuilder(context, FlyDubaiDatabase::class.java, "flydubai.db")
            .addMigrations(FlyDubaiDatabase.MIGRATION_1_2)
            .build()

    @Single
    fun bookingDao(database: FlyDubaiDatabase): BookingDao = database.bookingDao()
}
