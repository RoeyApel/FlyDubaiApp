package roey.apel.flydubaiapp.feature.booking.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import roey.apel.flydubaiapp.R
import roey.apel.flydubaiapp.core.presentation.component.ObserveAsEvents
import roey.apel.flydubaiapp.core.presentation.component.PurpleHeader
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.core.presentation.util.UiText
import roey.apel.flydubaiapp.designsystem.component.FlyDubaiPrimaryButton
import roey.apel.flydubaiapp.feature.booking.presentation.component.PaymentTextField
import roey.apel.flydubaiapp.feature.booking.presentation.navigation.BookingRoute
import roey.apel.flydubaiapp.feature.booking.presentation.util.CardNumberVisualTransformation
import roey.apel.flydubaiapp.feature.booking.presentation.util.ExpiryVisualTransformation
import roey.apel.flydubaiapp.feature.booking.presentation.util.PaymentTestTags
import roey.apel.flydubaiapp.feature.booking.presentation.util.paymentTag
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentAction
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentEvent
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentState
import roey.apel.flydubaiapp.feature.booking.presentation.viewmodel.PaymentViewModel

@Composable
fun PaymentRoot(
    route: BookingRoute.Payment,
    onNavigateToConfirmation: (bookingId: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is PaymentEvent.NavigateToConfirmation -> onNavigateToConfirmation(event.bookingId)
            is PaymentEvent.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(context))
            }
        }
    }

    PaymentScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun PaymentScreen(
    state: PaymentState,
    onAction: (PaymentAction) -> Unit,
    onBackClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onAction(PaymentAction.OnPayClick)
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            PurpleHeader(
                title = stringResource(R.string.payment_title),
                subtitle = stringResource(R.string.payment_subtitle, state.seatLabel),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.paymentTag(PaymentTestTags.BACK_BUTTON),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.common_back),
                        )
                    }
                },
            )
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PaymentTextField(
                            value = state.fullName,
                            onValueChange = { onAction(PaymentAction.OnFullNameChange(it)) },
                            label = stringResource(R.string.payment_full_name_label),
                            error = state.fullNameError?.asString(),
                            enabled = !state.isPaying,
                            onFocusLost = { onAction(PaymentAction.OnFullNameFocusLost) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.paymentTag(PaymentTestTags.FULL_NAME_FIELD),
                        )
                        PaymentTextField(
                            value = state.cardNumber,
                            onValueChange = { onAction(PaymentAction.OnCardNumberChange(it)) },
                            label = stringResource(R.string.payment_card_number_label),
                            error = state.cardNumberError?.asString(),
                            enabled = !state.isPaying,
                            onFocusLost = { onAction(PaymentAction.OnCardNumberFocusLost) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            visualTransformation = CardNumberVisualTransformation,
                            modifier = Modifier.paymentTag(PaymentTestTags.CARD_NUMBER_FIELD),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PaymentTextField(
                                value = state.expiry,
                                onValueChange = { onAction(PaymentAction.OnExpiryChange(it)) },
                                label = stringResource(R.string.payment_expiry_label),
                                placeholder = stringResource(R.string.payment_expiry_placeholder),
                                error = state.expiryError?.asString(),
                                enabled = !state.isPaying,
                                onFocusLost = { onAction(PaymentAction.OnExpiryFocusLost) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                visualTransformation = ExpiryVisualTransformation,
                                modifier = Modifier
                                    .weight(1f)
                                    .paymentTag(PaymentTestTags.EXPIRY_FIELD),
                            )
                            PaymentTextField(
                                value = state.cvv,
                                onValueChange = { onAction(PaymentAction.OnCvvChange(it)) },
                                label = stringResource(R.string.payment_cvv_label),
                                error = state.cvvError?.asString(),
                                enabled = !state.isPaying,
                                onFocusLost = { onAction(PaymentAction.OnCvvFocusLost) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(onDone = { submit() }),
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier
                                    .weight(1f)
                                    .paymentTag(PaymentTestTags.CVV_FIELD),
                            )
                        }
                    }
                }
                FlyDubaiPrimaryButton(
                    text = if (state.formattedPrice.isEmpty()) {
                        stringResource(R.string.payment_pay_button)
                    } else {
                        stringResource(R.string.payment_pay_button_with_price, state.formattedPrice)
                    },
                    onClick = submit,
                    enabled = state.canPay,
                    isLoading = state.isPaying,
                    modifier = Modifier.paymentTag(PaymentTestTags.PAY_BUTTON),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenPreview() {
    FlyDubaiTheme {
        PaymentScreen(
            state = PaymentState(
                fullName = "Roey Apel",
                cardNumber = "4242424242424242",
                expiry = "1228",
                cvv = "123",
                seatLabel = "5C",
                formattedPrice = "$33.50",
                canPay = true,
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenErrorPreview() {
    FlyDubaiTheme {
        PaymentScreen(
            state = PaymentState(
                cardNumber = "4242",
                seatLabel = "5C",
                cardNumberError = UiText.DynamicString("Enter a valid card number"),
            ),
            onAction = {},
            onBackClick = {},
        )
    }
}
