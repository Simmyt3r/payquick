package com.aistudio.payquick.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.ActivityType
import com.aistudio.payquick.domain.DateFormatter
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.domain.VtuPlan
import com.aistudio.payquick.domain.VtuQuote
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.components.MessageBanner
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.theme.AirtelRed
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue50
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.DstvBlue
import com.aistudio.payquick.ui.theme.GloGreen
import com.aistudio.payquick.ui.theme.GotvOrange
import com.aistudio.payquick.ui.theme.Mobile9Green
import com.aistudio.payquick.ui.theme.MonoFontFamily
import com.aistudio.payquick.ui.theme.MtnText
import com.aistudio.payquick.ui.theme.MtnYellow
import com.aistudio.payquick.ui.theme.StartimesRed

private fun providerStyle(serviceId: String): Pair<Color, Color> = when {
    serviceId.startsWith("mtn") -> MtnYellow to MtnText
    serviceId.startsWith("airtel") -> AirtelRed to Color.White
    serviceId.startsWith("glo") -> GloGreen to Color.White
    serviceId.startsWith("etisalat") -> Mobile9Green to Color.White
    serviceId == "dstv" -> DstvBlue to Color.White
    serviceId == "gotv" -> GotvOrange to Color.White
    serviceId == "startimes" -> StartimesRed to Color.White
    else -> BrandBlue700 to Color.White
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VtuScreen(
    state: PayquickUiState,
    onSelectCategory: (VtuCategory) -> Unit,
    onSelectService: (String) -> Unit,
    onPrepareQuote: (beneficiary: String, contactPhone: String, amountInput: String, plan: VtuPlan?) -> Unit,
    onSavePreviewOrder: (VtuQuote, String, () -> Unit) -> Unit,
    onClearQuote: () -> Unit,
    onOpenReceipt: (ActivityRecord) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var beneficiary by rememberSaveable(state.vtuCategory) { mutableStateOf("") }
    var contactPhone by rememberSaveable { mutableStateOf("") }
    var airtimeAmount by rememberSaveable { mutableStateOf("500") }
    var selectedPlanCode by rememberSaveable(state.vtuCategory, state.vtuServiceId) { mutableStateOf<String?>(null) }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    val services = PayquickCatalog.servicesFor(state.vtuCategory)
    val selectedPlan = remember(selectedPlanCode, state.vtuPlans) {
        state.vtuPlans.firstOrNull { it.code == selectedPlanCode }
    }
    val vtuHistory = remember(state.activities) {
        state.activities.filter { it.type != ActivityType.FUNDING && it.type != ActivityType.ELECTRICITY }
    }
    val categories = VtuCategory.entries

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Airtime, data & TV", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Standard form checkout without AI or meter automation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { PreviewBanner() }

        // Category tabs
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                TabRow(
                    selectedTabIndex = categories.indexOf(state.vtuCategory),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = BrandBlue700,
                ) {
                    categories.forEach { category ->
                        Tab(
                            selected = state.vtuCategory == category,
                            onClick = { onSelectCategory(category) },
                            text = {
                                Text(
                                    text = when (category) {
                                        VtuCategory.AIRTIME -> "Airtime"
                                        VtuCategory.DATA -> "Data"
                                        VtuCategory.TV -> "Cable TV"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag("vtu_tab_${category.id}"),
                        )
                    }
                }
            }
        }

        if (state.error != null) {
            item { MessageBanner(text = state.error, isError = true) }
        }
        if (state.notice != null) {
            item { MessageBanner(text = state.notice, isError = false) }
        }

        // Main VTU Form Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("Select provider", style = MaterialTheme.typography.titleMedium)

                    if (state.vtuCategory == VtuCategory.AIRTIME) {
                        NetworkSelectorGrid(
                            networks = services,
                            selectedServiceId = state.vtuServiceId,
                            onSelect = onSelectService,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            services.forEach { service ->
                                val (brandBg, brandText) = providerStyle(service.id)
                                val isSelected = state.vtuServiceId == service.id
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable { onSelectService(service.id) }
                                        .testTag("vtu_provider_${service.id}"),
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isSelected) brandBg else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) brandBg else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                    ) {
                                        Text(
                                            text = service.name,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) brandText else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val activeService = PayquickCatalog.serviceById(state.vtuServiceId)
                    OutlinedTextField(
                        value = beneficiary,
                        onValueChange = { input ->
                            val maxLen = if (state.vtuCategory == VtuCategory.TV) 16 else 11
                            beneficiary = input.filter { it.isDigit() }.take(maxLen)
                            onClearQuote()
                        },
                        label = {
                            Text(
                                if (state.vtuCategory == VtuCategory.TV) {
                                    activeService?.inputLabel ?: "Smartcard / IUC number"
                                } else {
                                    "Recipient phone"
                                },
                            )
                        },
                        placeholder = {
                            Text(if (state.vtuCategory == VtuCategory.TV) "Enter decoder ID (8–16 digits)" else "08012345678")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (state.vtuCategory == VtuCategory.TV) KeyboardType.Number else KeyboardType.Phone,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("vtu_beneficiary_input"),
                        shape = MaterialTheme.shapes.medium,
                    )

                    if (state.vtuCategory == VtuCategory.TV) {
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { input -> contactPhone = input.filter { it.isDigit() }.take(11) },
                            label = { Text("Your mobile number (for receipt)") },
                            placeholder = { Text("08012345678") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("vtu_contact_phone_input"),
                            shape = MaterialTheme.shapes.medium,
                        )
                    }

                    if (state.vtuCategory == VtuCategory.AIRTIME) {
                        val isAirtimeAmountError = airtimeAmount.isNotEmpty() &&
                            com.aistudio.payquick.domain.Validators.parseWholeNairaToKobo(airtimeAmount, 100L, 200_000L) == null
                        Text("Amount (₦)", style = MaterialTheme.typography.titleSmall)
                        AirtimeAmountFields(
                            amountInput = airtimeAmount,
                            isError = isAirtimeAmountError,
                            onAmountChange = { input ->
                                airtimeAmount = input
                                onClearQuote()
                            },
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (state.vtuCategory == VtuCategory.TV) "Available TV bouquets (reference catalog)" else "Available data plans (reference catalog)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            state.vtuPlans.forEach { plan ->
                                val isPlanSelected = plan.code == selectedPlanCode
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedPlanCode = plan.code
                                            onClearQuote()
                                        }
                                        .testTag("vtu_plan_${plan.code}"),
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isPlanSelected) BrandBlue50 else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isPlanSelected) 1.5.dp else 1.dp,
                                        color = if (isPlanSelected) BrandBlue700 else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(plan.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                            Text(
                                                text = listOf(plan.code, plan.validityNote).filter { it.isNotBlank() }.joinToString(" · "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = MoneyFormatter.formatKobo(plan.amountKobo),
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                                color = BrandBlue700,
                                            )
                                            if (isPlanSelected) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BrandBlue700, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onPrepareQuote(beneficiary, contactPhone, airtimeAmount, selectedPlan) },
                        enabled = !state.busy && (state.vtuCategory == VtuCategory.AIRTIME || selectedPlan != null),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("vtu_review_purchase_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                    ) {
                        Text("Review purchase")
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Quote review panel
        val quote = state.activeVtuQuote
        if (quote != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = BrandBlue50,
                    border = BorderStroke(1.5.dp, BrandBlue700),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Review your purchase", style = MaterialTheme.typography.titleLarge)
                        Text("Recipient: ${quote.beneficiary}", style = MaterialTheme.typography.bodyMedium)
                        quote.verifiedCustomerName?.let {
                            Text("Subscriber: $it", style = MaterialTheme.typography.bodySmall)
                        }
                        quote.planName?.let {
                            Text("Plan: $it", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Service", style = MaterialTheme.typography.bodySmall)
                            Text(MoneyFormatter.formatKobo(quote.amountKobo), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Fee", style = MaterialTheme.typography.bodySmall)
                            Text(MoneyFormatter.formatKobo(quote.feeKobo), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleMedium)
                            Text(
                                MoneyFormatter.formatKobo(quote.totalKobo),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = BrandBlue700,
                            )
                        }
                        Text(
                            text = "Quote expires at ${DateFormatter.formatTime(quote.expiresAtMillis)}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = quote.message,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AmberTintInk,
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm using your account password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth().testTag("vtu_confirm_password_input"),
                            shape = MaterialTheme.shapes.medium,
                        )
                        OutlinedButton(
                            onClick = {
                                onSavePreviewOrder(quote, confirmPassword) {
                                    confirmPassword = ""
                                }
                            },
                            enabled = !state.busy && confirmPassword.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("vtu_save_preview_button"),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandBlue700, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Save preview request (₦0.00 charged)", color = BrandBlue700)
                        }
                    }
                }
            }
        }

        // Recent VTU history
        item {
            Text("Your VTU requests", style = MaterialTheme.typography.titleLarge)
        }
        if (vtuHistory.isEmpty()) {
            item {
                Text(
                    text = "No VTU requests yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(vtuHistory, key = { it.id }) { record ->
                ActivityRowCard(record = record, onClick = { onOpenReceipt(record) })
            }
        }
    }
}
