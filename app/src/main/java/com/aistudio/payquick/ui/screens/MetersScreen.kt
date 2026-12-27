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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.domain.DateFormatter
import com.aistudio.payquick.domain.ElectricityQuote
import com.aistudio.payquick.domain.MeterProfile
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.components.MessageBanner
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.components.ServiceIconBadge
import com.aistudio.payquick.ui.components.StatusPill
import com.aistudio.payquick.ui.theme.AmberTintBg
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue50
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MetersScreen(
    state: PayquickUiState,
    onAddMeter: (nickname: String, discoId: String, number: String, type: String, onSaved: () -> Unit) -> Unit,
    onDeleteMeter: (String) -> Unit,
    onVerifyMeter: (MeterProfile) -> Unit,
    onSelectMeterForQuote: (MeterProfile?) -> Unit,
    onRequestQuote: (MeterProfile, String) -> Unit,
    onSavePreviewOrder: (ElectricityQuote, String, String, () -> Unit) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var nickname by rememberSaveable { mutableStateOf("") }
    var discoId by rememberSaveable { mutableStateOf(PayquickCatalog.discos.first().id) }
    var discoExpanded by remember { mutableStateOf(false) }
    var meterNumber by rememberSaveable { mutableStateOf("") }
    var meterType by rememberSaveable { mutableStateOf("prepaid") }
    var showAddForm by rememberSaveable { mutableStateOf(false) }

    var quoteAmount by rememberSaveable { mutableStateOf("2000") }
    var recipientPhone by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var meterPendingDelete by remember { mutableStateOf<MeterProfile?>(null) }

    val selectedDisco = PayquickCatalog.discoById(discoId)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Your meters", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "Manage prepaid & postpaid DISCO meters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = { showAddForm = !showAddForm },
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                    modifier = Modifier.testTag("toggle_add_meter_button"),
                ) {
                    Icon(if (showAddForm) Icons.Rounded.Close else Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (showAddForm) "Hide" else "Add")
                }
            }
        }

        item { PreviewBanner() }

        if (state.error != null) {
            item { MessageBanner(text = state.error, isError = true) }
        }
        if (state.notice != null) {
            item { MessageBanner(text = state.notice, isError = false) }
        }

        // Add meter form card
        if (showAddForm || state.meters.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Add a meter", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it.take(40) },
                            label = { Text("Nickname") },
                            placeholder = { Text("Home, Shop, Office") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("meter_nickname_input"),
                            shape = MaterialTheme.shapes.medium,
                        )

                        ExposedDropdownMenuBox(
                            expanded = discoExpanded,
                            onExpandedChange = { discoExpanded = !discoExpanded },
                        ) {
                            OutlinedTextField(
                                value = "${selectedDisco.name} (${selectedDisco.shortName})",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Distribution company") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = discoExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("meter_disco_dropdown"),
                                shape = MaterialTheme.shapes.medium,
                            )
                            ExposedDropdownMenu(
                                expanded = discoExpanded,
                                onDismissRequest = { discoExpanded = false },
                            ) {
                                PayquickCatalog.discos.forEach { disco ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text("${disco.name} (${disco.shortName})", style = MaterialTheme.typography.bodyMedium)
                                                Text(disco.coverage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        },
                                        onClick = {
                                            discoId = disco.id
                                            discoExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = meterNumber,
                            onValueChange = { input -> meterNumber = input.filter { it.isDigit() }.take(18) },
                            label = { Text("Meter number") },
                            placeholder = { Text("8–18 digits") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("meter_number_input"),
                            shape = MaterialTheme.shapes.medium,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("prepaid" to "Prepaid", "postpaid" to "Postpaid").forEach { (value, label) ->
                                FilterChip(
                                    selected = meterType == value,
                                    onClick = { meterType = value },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("meter_type_$value"),
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onAddMeter(nickname, discoId, meterNumber, meterType) {
                                    nickname = ""
                                    meterNumber = ""
                                    showAddForm = false
                                }
                            },
                            enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_meter_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Save meter")
                        }

                        Text(
                            text = "A saved meter is not automatically eligible for remote token loading. Manual token entry remains available.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Saved meters list
        items(state.meters, key = { it.id }) { meter ->
            MeterCard(
                meter = meter,
                busy = state.busy,
                isSelected = state.selectedMeterForQuote?.id == meter.id,
                onVerify = { onVerifyMeter(meter) },
                onQuote = { onSelectMeterForQuote(meter) },
                onDelete = { meterPendingDelete = meter },
            )
        }

        // Active Electricity Quote Panel
        val selectedMeter = state.selectedMeterForQuote
        if (selectedMeter != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, BrandBlue700),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Electricity quote", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${selectedMeter.nickname} · ${selectedMeter.meterNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onSelectMeterForQuote(null) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close quote")
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PayquickCatalog.electricityPresetsNaira.forEach { preset ->
                                FilterChip(
                                    selected = quoteAmount == preset.toString(),
                                    onClick = { quoteAmount = preset.toString() },
                                    label = { Text(MoneyFormatter.formatWholeNaira(preset)) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = quoteAmount,
                            onValueChange = { input -> quoteAmount = input.filter { it.isDigit() } },
                            label = { Text("Amount (₦)") },
                            placeholder = { Text("500 – 200,000") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("electricity_amount_input"),
                            shape = MaterialTheme.shapes.medium,
                        )

                        Button(
                            onClick = { onRequestQuote(selectedMeter, quoteAmount) },
                            enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("get_electricity_quote_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                        ) {
                            Text("Get quote")
                            Spacer(modifier = Modifier.size(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }

                        val quote = state.activeElectricityQuote
                        if (quote != null) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = BrandBlue50,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = MoneyFormatter.formatKobo(quote.totalKobo),
                                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                        color = BrandBlue700,
                                    )
                                    Text(
                                        text = "Loading: ${if (quote.remoteLoadingSupported) "Verified remote-capable" else "Manual token fallback"}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "Customer: ${quote.verifiedCustomerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "Quote expires at ${DateFormatter.formatTime(quote.expiresAtMillis)}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                    Text(
                                        text = quote.message,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = AmberTintInk,
                                    )
                                }
                            }

                            // Optional preview order log (clearly labeled preview — never debits funds)
                            Text(
                                text = "Log preview request (no real charge)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            OutlinedTextField(
                                value = recipientPhone,
                                onValueChange = { input -> recipientPhone = input.filter { it.isDigit() }.take(11) },
                                label = { Text("Recipient mobile") },
                                placeholder = { Text("08012345678") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth().testTag("electricity_phone_input"),
                                shape = MaterialTheme.shapes.medium,
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Confirm with account password") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth().testTag("electricity_confirm_password_input"),
                                shape = MaterialTheme.shapes.medium,
                            )
                            OutlinedButton(
                                onClick = {
                                    onSavePreviewOrder(quote, recipientPhone, confirmPassword) {
                                        confirmPassword = ""
                                    }
                                },
                                enabled = !state.busy && recipientPhone.length == 11 && confirmPassword.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("electricity_log_preview_button"),
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Text("Save preview order (₦0.00 charged)", color = BrandBlue700)
                            }
                        }
                    }
                }
            }
        }
    }

    meterPendingDelete?.let { meter ->
        AlertDialog(
            onDismissRequest = { meterPendingDelete = null },
            title = { Text("Remove saved meter?") },
            text = { Text("Remove ${meter.nickname} (${meter.meterNumber}) from your saved meters?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMeter(meter.id)
                        meterPendingDelete = null
                    },
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { meterPendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun MeterCard(
    meter: MeterProfile,
    busy: Boolean,
    isSelected: Boolean,
    onVerify: () -> Unit,
    onQuote: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) BrandBlue700 else MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ServiceIconBadge(Icons.Rounded.Bolt, AmberTintBg, AmberTintInk, 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(meter.nickname, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${meter.discoName} · ${meter.meterType.replaceFirstChar { it.uppercase() }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete meter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column {
                Text("Meter number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = meter.meterNumber,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                )
            }

            if (meter.verifiedCustomerName != null) {
                Text(
                    text = meter.verifiedCustomerName,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandBlue700,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = if (meter.remoteLoadingVerified) "Remote verified" else "Manual token entry",
                    isPositive = meter.remoteLoadingVerified,
                    isWarning = !meter.remoteLoadingVerified,
                )
                if (meter.meterType == "prepaid") {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = onVerify, enabled = !busy) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Verify")
                        }
                        TextButton(onClick = onQuote, enabled = !busy) {
                            Text("Quote", color = BrandBlue700)
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
