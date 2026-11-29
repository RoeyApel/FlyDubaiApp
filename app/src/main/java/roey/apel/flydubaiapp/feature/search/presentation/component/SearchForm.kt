package roey.apel.flydubaiapp.feature.search.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.feature.search.presentation.util.SearchTestTags
import roey.apel.flydubaiapp.feature.search.presentation.util.searchTag
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchAction
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchState

/**
 * The card with the origin and destination dropdowns, the swap button and the date field, plus the
 * cities loading bar and its retry row.
 */
@Composable
fun SearchForm(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isLoadingCities) {
                LinearProgressIndicator(modifier = Modifier.searchTag(SearchTestTags.CITIES_LOADING).fillMaxWidth())
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CityDropdownField(
                        label = stringResource(R.string.search_origin_label),
                        selectedCity = state.originCity,
                        cities = state.cities,
                        onCitySelect = { onAction(SearchAction.OnOriginCitySelect(it)) },
                        modifier = Modifier.searchTag(SearchTestTags.ORIGIN_FIELD),
                    )
                    CityDropdownField(
                        label = stringResource(R.string.search_destination_label),
                        selectedCity = state.destinationCity,
                        cities = state.cities,
                        onCitySelect = { onAction(SearchAction.OnDestinationCitySelect(it)) },
                        modifier = Modifier.searchTag(SearchTestTags.DESTINATION_FIELD),
                    )
                }
                IconButton(
                    onClick = { onAction(SearchAction.OnSwapCitiesClick) },
                    modifier = Modifier.searchTag(SearchTestTags.SWAP_BUTTON),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_swap_vert),
                        contentDescription = stringResource(R.string.search_swap_cities),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (state.hasCitiesLoadFailed) {
                Row(
                    modifier = Modifier.searchTag(SearchTestTags.CITIES_ERROR).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.search_cities_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(
                        onClick = { onAction(SearchAction.OnRetryLoadCitiesClick) },
                        modifier = Modifier.searchTag(SearchTestTags.RETRY_BUTTON),
                    ) {
                        Text(text = stringResource(R.string.search_cities_retry))
                    }
                }
            }
            TravelDateField(
                label = stringResource(R.string.search_date_label),
                date = state.date,
                onDateSelect = { onAction(SearchAction.OnDateSelect(it)) },
                modifier = Modifier.searchTag(SearchTestTags.DATE_FIELD),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchFormPreview() {
    FlyDubaiTheme {
        SearchForm(
            state = SearchState(
                cities = listOf(City(1, "Pune"), City(2, "Mumbai")),
                originCity = City(1, "Pune"),
                destinationCity = City(2, "Mumbai"),
                date = LocalDate.of(2026, 12, 2),
            ),
            onAction = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
