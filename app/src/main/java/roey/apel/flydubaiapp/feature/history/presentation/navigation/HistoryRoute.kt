package roey.apel.flydubaiapp.feature.history.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface HistoryRoute : NavKey {
    @Serializable
    data object History : HistoryRoute
}
