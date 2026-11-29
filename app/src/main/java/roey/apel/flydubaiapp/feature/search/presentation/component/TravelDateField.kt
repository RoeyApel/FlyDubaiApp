package roey.apel.flydubaiapp.feature.search.presentation.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme

private val DisplayFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

/**
 * Read-only field showing the chosen travel [date]. Tapping it opens a calendar where only
 * today and later days can be picked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelDateField(
    label: String,
    date: LocalDate?,
    onDateSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPickerVisible by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    // A read-only text field swallows clicks, so open the picker when a press is released on it.
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) isPickerVisible = true
        }
    }

    OutlinedTextField(
        value = date?.format(DisplayFormatter).orEmpty(),
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(text = label) },
        leadingIcon = { Icon(painter = painterResource(R.drawable.ic_date_range), contentDescription = null) },
        interactionSource = interactionSource,
        modifier = modifier.fillMaxWidth(),
    )

    if (isPickerVisible) {
        val today = remember { LocalDate.now() }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date?.toUtcMillis(),
            selectableDates = remember(today) { FutureDates(today) },
        )
        DatePickerDialog(
            onDismissRequest = { isPickerVisible = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { onDateSelect(it.toLocalDateUtc()) }
                        isPickerVisible = false
                    },
                ) {
                    Text(text = stringResource(R.string.search_date_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { isPickerVisible = false }) {
                    Text(text = stringResource(R.string.search_date_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** The Material date picker works in UTC midnight millis, so compare days in UTC. */
@OptIn(ExperimentalMaterial3Api::class)
private class FutureDates(private val today: LocalDate) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        !utcTimeMillis.toLocalDateUtc().isBefore(today)

    override fun isSelectableYear(year: Int): Boolean = year >= today.year
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDateUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Preview(showBackground = true)
@Composable
private fun TravelDateFieldPreview() {
    FlyDubaiTheme {
        TravelDateField(label = "Select date", date = LocalDate.of(2026, 12, 2), onDateSelect = {})
    }
}
