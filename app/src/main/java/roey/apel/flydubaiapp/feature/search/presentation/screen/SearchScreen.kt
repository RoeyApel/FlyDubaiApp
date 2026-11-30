package roey.apel.flydubaiapp.feature.search.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.presentation.component.PurpleHeader
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.designsystem.component.FlyDubaiPrimaryButton
import roey.apel.flydubaiapp.feature.search.presentation.util.SearchTestTags
import roey.apel.flydubaiapp.feature.search.presentation.util.searchTag
import roey.apel.flydubaiapp.feature.search.presentation.component.BusIllustration
import roey.apel.flydubaiapp.feature.search.presentation.component.SearchForm
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchAction
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchEvent
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchState
import roey.apel.flydubaiapp.feature.search.presentation.viewmodel.SearchViewModel

@Composable
fun SearchRoot(
    onNavigateToResults: (originCityId: Int, destinationCityId: Int, date: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is SearchEvent.NavigateToResults -> onNavigateToResults(event.originCityId, event.destinationCityId, event.date)
            is SearchEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    SearchScreen(
        state = state,
        onAction = viewModel::onAction,
        onHistoryClick = onNavigateToHistory,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun SearchScreen(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
    onHistoryClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    if (state.isLogoutDialogVisible) {
        LogoutDialog(onAction = onAction)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        // The header draws behind the status bar and pads itself.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            // With a name the greeting leads and the question becomes the subtitle, as in the mockup.
            val firstName = state.userFirstName
            PurpleHeader(
                title = if (firstName != null) {
                    stringResource(R.string.search_greeting, firstName)
                } else {
                    stringResource(R.string.search_title)
                },
                subtitle = if (firstName != null) {
                    stringResource(R.string.search_title)
                } else {
                    stringResource(R.string.search_subtitle)
                },
                actions = {
                    IconButton(
                        onClick = onHistoryClick,
                        modifier = Modifier.searchTag(SearchTestTags.HISTORY_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_history),
                            contentDescription = stringResource(R.string.search_history),
                        )
                    }
                    IconButton(
                        onClick = { onAction(SearchAction.OnLogoutClick) },
                        modifier = Modifier.searchTag(SearchTestTags.LOGOUT_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_logout),
                            contentDescription = stringResource(R.string.search_logout),
                        )
                    }
                },
            ) {
                BusIllustration()
            }

            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SearchForm(
                    state = state,
                    onAction = onAction,
                )
                FlyDubaiPrimaryButton(
                    text = stringResource(R.string.search_button),
                    onClick = { onAction(SearchAction.OnSearchClick) },
                    enabled = state.canSearch,
                    modifier = Modifier.searchTag(SearchTestTags.SEARCH_BUTTON),
                )
            }
        }
    }
}

@Composable
private fun LogoutDialog(onAction: (SearchAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(SearchAction.OnLogoutDismiss) },
        title = { Text(stringResource(R.string.search_logout_title)) },
        text = { Text(stringResource(R.string.search_logout_message)) },
        confirmButton = {
            TextButton(
                onClick = { onAction(SearchAction.OnLogoutConfirm) },
                modifier = Modifier.searchTag(SearchTestTags.LOGOUT_CONFIRM_BUTTON),
            ) {
                Text(stringResource(R.string.search_logout_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onAction(SearchAction.OnLogoutDismiss) },
                modifier = Modifier.searchTag(SearchTestTags.LOGOUT_CANCEL_BUTTON),
            ) {
                Text(stringResource(R.string.search_logout_cancel))
            }
        },
        modifier = Modifier.searchTag(SearchTestTags.LOGOUT_DIALOG),
    )
}

private val PreviewCities = listOf(City(1, "Pune"), City(2, "Mumbai"), City(3, "Nashik"))

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    FlyDubaiTheme {
        SearchScreen(state = SearchState(cities = PreviewCities), onAction = {}, onHistoryClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenFilledPreview() {
    FlyDubaiTheme {
        SearchScreen(
            state = SearchState(
                userFirstName = "Roey",
                cities = PreviewCities,
                originCity = PreviewCities[0],
                destinationCity = PreviewCities[1],
                date = LocalDate.of(2026, 12, 2),
            ),
            onAction = {},
            onHistoryClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenLoadFailedPreview() {
    FlyDubaiTheme {
        SearchScreen(state = SearchState(hasCitiesLoadFailed = true), onAction = {}, onHistoryClick = {})
    }
}
