package roey.apel.flydubaiapp.feature.auth.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AuthRoute : NavKey {
    @Serializable
    data object Auth : AuthRoute
}
