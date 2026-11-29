package roey.apel.flydubaiapp.feature.search.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme

/** Read-only field that opens a menu with the available [cities] (the list comes from the server). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDropdownField(
    label: String,
    selectedCity: City?,
    cities: List<City>,
    onCitySelect: (City) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedCity?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            enabled = enabled,
            label = { Text(text = label) },
            leadingIcon = { Icon(painter = painterResource(R.drawable.ic_location_on), contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (cities.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.search_no_cities)) },
                    onClick = { expanded = false },
                    enabled = false,
                )
            }
            cities.forEach { city ->
                DropdownMenuItem(
                    text = { Text(text = city.name) },
                    onClick = {
                        onCitySelect(city)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CityDropdownFieldPreview() {
    FlyDubaiTheme {
        CityDropdownField(
            label = "From",
            selectedCity = City(id = 1, name = "Pune"),
            cities = listOf(City(1, "Pune"), City(2, "Mumbai")),
            onCitySelect = {},
        )
    }
}
