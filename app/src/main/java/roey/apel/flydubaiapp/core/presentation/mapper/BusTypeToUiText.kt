package roey.apel.flydubaiapp.core.presentation.mapper

import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.core.presentation.util.UiText

fun BusType.toUiText(): UiText {
    val resId = when (this) {
        BusType.AC_SLEEPER_2_2 -> R.string.bus_type_ac_sleeper
        BusType.AC_SEATER_2_2 -> R.string.bus_type_ac_seater
        BusType.NON_AC_SEATER_2_2 -> R.string.bus_type_non_ac_seater
    }
    return UiText.StringResource(resId)
}
