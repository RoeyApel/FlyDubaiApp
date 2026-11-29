package roey.apel.flydubaiapp.di

import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Module
import roey.apel.flydubaiapp.core.presentation.main.MainViewModel
import roey.apel.flydubaiapp.core.domain.repository.SessionStorage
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
class AppModule {

    // Declared here because the root package isn't component-scanned (that would rescan every feature).
    @KoinViewModel
    fun mainViewModel(sessionStorage: SessionStorage): MainViewModel = MainViewModel(sessionStorage)
}
