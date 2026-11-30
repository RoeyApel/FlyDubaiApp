package roey.apel.flydubaiapp.feature.booking.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.designsystem.component.FlyDubaiPrimaryButton
import roey.apel.flydubaiapp.designsystem.theme.FlyDubaiColors
import roey.apel.flydubaiapp.feature.booking.presentation.component.SuccessCheck
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute
import roey.apel.flydubaiapp.feature.booking.presentation.util.ConfirmationTestTags
import roey.apel.flydubaiapp.feature.booking.presentation.util.confirmationTag
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationState
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.ConfirmationViewModel

@Composable
fun ConfirmationRoot(
    route: BookingRoute.Confirmation,
    onBackToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: ConfirmationViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Going back would return to the payment form and could buy the seat twice, so back goes home.
    BackHandler(onBack = onBackToHome)

    ConfirmationScreen(
        state = state,
        onBackToHomeClick = onBackToHome,
        onViewTripsClick = onNavigateToHistory,
    )
}

@Composable
fun ConfirmationScreen(
    state: ConfirmationState,
    onBackToHomeClick: () -> Unit,
    onViewTripsClick: () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            SuccessCheck()
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.confirmation_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .semantics { heading() }
                    .confirmationTag(ConfirmationTestTags.TITLE),
            )
            Spacer(modifier = Modifier.height(24.dp))
            when {
                state.isLoading -> CircularProgressIndicator()
                state.hasLoadFailed -> Text(
                    text = stringResource(R.string.confirmation_details_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                else -> PaymentDetails(state = state)
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
                onClick = onViewTripsClick,
                modifier = Modifier.confirmationTag(ConfirmationTestTags.VIEW_TRIPS_BUTTON),
            ) {
                Text(stringResource(R.string.confirmation_view_trips))
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlyDubaiPrimaryButton(
                text = stringResource(R.string.confirmation_back_home),
                onClick = onBackToHomeClick,
                modifier = Modifier.confirmationTag(ConfirmationTestTags.BACK_TO_HOME_BUTTON),
            )
        }
    }
}

@Composable
private fun PaymentDetails(state: ConfirmationState) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.confirmation_transaction, state.transactionNumber),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.confirmationTag(ConfirmationTestTags.TRANSACTION_NUMBER),
        )
        HorizontalDivider()
        Text(
            text = stringResource(R.string.confirmation_amount_paid, state.formattedAmountPaid),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = FlyDubaiColors.SuccessGreen,
            modifier = Modifier.confirmationTag(ConfirmationTestTags.AMOUNT_PAID),
        )
        Text(
            text = stringResource(R.string.confirmation_paid_with, state.cardLast4),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationScreenPreview() {
    FlyDubaiTheme {
        ConfirmationScreen(
            state = ConfirmationState(
                transactionNumber = "TXN-8F3K2Q9D",
                formattedAmountPaid = "$33.50",
                cardLast4 = "4242",
            ),
            onBackToHomeClick = {},
            onViewTripsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmationScreenFailedPreview() {
    FlyDubaiTheme {
        ConfirmationScreen(
            state = ConfirmationState(hasLoadFailed = true),
            onBackToHomeClick = {},
            onViewTripsClick = {},
        )
    }
}
