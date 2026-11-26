package roey.apel.flydubaiapp.di

import org.koin.core.annotation.Module
import roey.apel.flydubaiapp.feature.auth.di.AuthModule
import roey.apel.flydubaiapp.feature.booking.di.BookingModule
import roey.apel.flydubaiapp.feature.history.di.HistoryModule
import roey.apel.flydubaiapp.feature.search.di.SearchModule

@Module(
    includes = [
        CoreModule::class,
        AuthModule::class,
        SearchModule::class,
        BookingModule::class,
        HistoryModule::class,
    ],
)
class AppModule
