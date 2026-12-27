package com.aistudio.payquick.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.domain.Validators
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.components.MessageBanner
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    state: PayquickUiState,
    onSubmitFundingIntent: (amountInput: String, onDone: () -> Unit) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var amountInput by rememberSaveable { mutableStateOf("5000") }
    val validKobo = Validators.parseWholeNairaToKobo(amountInput, minNaira = 100L, maxNaira = 200_000L)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Your wallet", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Balance reflects verified ledger activity only.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { PreviewBanner() }

        if (state.error != null) {
            item { MessageBanner(text = state.error, isError = true) }
        }
        if (state.notice != null) {
            item { MessageBanner(text = state.notice, isError = false) }
        }

        // Wallet overview card
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = BrandBlue700)
                        Text("Wallet overview", style = MaterialTheme.typography.titleMedium, color = BrandBlue700)
                    }
                    Text(
                        text = MoneyFormatter.formatKobo(state.balanceKobo),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "Currency: NGN · Ledger mode: Preview",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = MintTintInk,
                            modifier = Modifier.size(16.dp).padding(top = 1.dp),
                        )
                        Text(
                            text = "No client application can directly credit a wallet balance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Fund wallet card
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("Fund wallet", style = MaterialTheme.typography.titleLarge)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PayquickCatalog.fundingPresetsNaira.forEach { preset ->
                            FilterChip(
                                selected = amountInput == preset.toString(),
                                onClick = { amountInput = preset.toString() },
                                label = { Text(MoneyFormatter.formatWholeNaira(preset)) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { input -> amountInput = input.filter { it.isDigit() } },
                        label = { Text("Amount (₦)") },
                        placeholder = { Text("100 – 200,000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("wallet_fund_amount_input"),
                        shape = MaterialTheme.shapes.medium,
                    )

                    if (validKobo != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Amount to fund", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(MoneyFormatter.formatKobo(validKobo), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Processing fee", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₦0.00", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total checkout", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    MoneyFormatter.formatKobo(validKobo),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = BrandBlue700,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onSubmitFundingIntent(amountInput) {} },
                        enabled = !state.busy && validKobo != null,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("wallet_fund_submit_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Log funding intent (preview)")
                    }

                    Text(
                        text = "Checkout remains unavailable until the verified payment sandbox (Paystack/Flutterwave) is enabled by the operator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
