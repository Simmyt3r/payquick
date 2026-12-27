package com.aistudio.payquick.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.R
import com.aistudio.payquick.domain.DateFormatter
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.PayquickCatalog
import com.aistudio.payquick.domain.Validators
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.domain.VtuQuote
import com.aistudio.payquick.domain.VtuService
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.components.MessageBanner
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.theme.AirtelRed
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue400
import com.aistudio.payquick.ui.theme.BrandBlue50
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.BrandNavy
import com.aistudio.payquick.ui.theme.GloGreen
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.Mobile9Green
import com.aistudio.payquick.ui.theme.MonoFontFamily
import com.aistudio.payquick.ui.theme.MtnText
import com.aistudio.payquick.ui.theme.MtnYellow

private fun airtimeBrandColors(serviceId: String): Pair<Color, Color> = when (serviceId) {
    "mtn" -> MtnYellow to MtnText
    "airtel" -> AirtelRed to Color.White
    "glo" -> GloGreen to Color.White
    "etisalat" -> Mobile9Green to Color.White
    else -> BrandBlue700 to Color.White
}

private fun suggestNetworkFromPrefix(phone: String): String? {
    if (phone.length < 4) return null
    val prefix = phone.take(4)
    return when (prefix) {
        "0803", "0806", "0703", "0706", "0813", "0816", "0810", "0814", "0903", "0906", "0913", "0916" -> "mtn"
        "0802", "0808", "0708", "0812", "0701", "0902", "0901", "0904", "0907", "0912" -> "airtel"
        "0805", "0807", "0705", "0815", "0811", "0905", "0915" -> "glo"
        "0809", "0818", "0817", "0909", "0908" -> "etisalat"
        else -> null
    }
}

/**
 * Dedicated Airtime purchase form screen with network selector cards,
 * Nigerian phone validation with prefix suggestion, amount presets + custom input,
 * and Payquick v2 quote review / password-confirmed preview logging.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyAirtimeScreen(
    state: PayquickUiState,
    onBack: () -> Unit,
    onSelectNetwork: (String) -> Unit,
    onPrepareQuote: (phone: String, amountInput: String) -> Unit,
    onSavePreviewOrder: (VtuQuote, String, () -> Unit) -> Unit,
    onClearQuote: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val networks = PayquickCatalog.airtimeServices
    val selectedServiceId = if (networks.any { it.id == state.vtuServiceId }) {
        state.vtuServiceId
    } else {
        networks.first().id
    }
    val selectedService = networks.first { it.id == selectedServiceId }

    var phone by rememberSaveable { mutableStateOf("") }
    var amountInput by rememberSaveable { mutableStateOf("500") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    val isPhoneValid = Validators.isValidPhone(phone)
    val parsedAmountKobo = Validators.parseWholeNairaToKobo(
        input = amountInput,
        minNaira = 100L,
        maxNaira = 200_000L,
    )
    val suggestedNetworkId = remember(phone) { suggestNetworkFromPrefix(phone) }
    val showAmountError = amountInput.isNotEmpty() && parsedAmountKobo == null

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Buy Airtime", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("airtime_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Compact Wallet Balance Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(Brush.linearGradient(listOf(BrandNavy, BrandBlue700, BrandBlue400)))
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color(0xFFD3E3FF),
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Wallet balance",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD3E3FF),
                            )
                        }
                        Text(
                            text = if (state.balanceHidden) "₦ ••••••" else MoneyFormatter.formatKobo(state.balanceKobo),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                        )
                    }
                }

                PreviewBanner()

                if (state.error != null) {
                    MessageBanner(text = state.error, isError = true)
                }
                if (state.notice != null) {
                    MessageBanner(text = state.notice, isError = false)
                }

                // Network Selector Card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                            Text("Select network", style = MaterialTheme.typography.titleMedium)
                            if (suggestedNetworkId != null && suggestedNetworkId != selectedServiceId) {
                                val suggestedName = networks.firstOrNull { it.id == suggestedNetworkId }?.name
                                if (suggestedName != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BrandBlue50,
                                        modifier = Modifier
                                            .clickable {
                                                onSelectNetwork(suggestedNetworkId)
                                                onClearQuote()
                                            }
                                            .testTag("airtime_prefix_suggestion_chip"),
                                    ) {
                                        Text(
                                            text = "Looks like $suggestedName · Tap",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandBlue700,
                                        )
                                    }
                                }
                            }
                        }

                        NetworkSelectorGrid(
                            networks = networks,
                            selectedServiceId = selectedServiceId,
                            onSelect = { id ->
                                onSelectNetwork(id)
                                onClearQuote()
                            },
                        )
                    }
                }

                // Phone Number Input Card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Phone number", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { input ->
                                phone = input.filter { it.isDigit() }.take(11)
                                onClearQuote()
                            },
                            placeholder = { Text("08012345678") },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null)
                            },
                            trailingIcon = {
                                when {
                                    isPhoneValid -> Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Valid phone number",
                                        tint = MintTintInk,
                                    )
                                    phone.isNotEmpty() -> IconButton(onClick = { phone = ""; onClearQuote() }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear phone number")
                                    }
                                }
                            },
                            isError = phone.length == 11 && !isPhoneValid,
                            supportingText = {
                                Text(
                                    text = if (phone.length == 11 && !isPhoneValid) {
                                        stringResource(R.string.error_invalid_phone)
                                    } else {
                                        "Enter the 11-digit Nigerian number receiving ${selectedService.name} airtime"
                                    },
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("airtime_phone_input"),
                            shape = MaterialTheme.shapes.medium,
                        )
                    }
                }

                // Amount Input Card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Amount (₦)", style = MaterialTheme.typography.titleMedium)
                        AirtimeAmountFields(
                            amountInput = amountInput,
                            isError = showAmountError,
                            onAmountChange = { next ->
                                amountInput = next
                                onClearQuote()
                            },
                        )
                    }
                }

                // Review Purchase CTA
                Button(
                    onClick = { onPrepareQuote(phone, amountInput) },
                    enabled = !state.busy && isPhoneValid && parsedAmountKobo != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("airtime_review_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue700),
                ) {
                    val amountLabel = parsedAmountKobo?.let { " — ${MoneyFormatter.formatKobo(it)}" }.orEmpty()
                    Text(
                        text = "Review ${selectedService.name} airtime$amountLabel",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Quote Review & Preview Confirmation Card
                val quote = state.activeVtuQuote?.takeIf { it.category == VtuCategory.AIRTIME }
                AnimatedVisibility(visible = quote != null) {
                    if (quote != null) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = BrandBlue50,
                            border = BorderStroke(1.5.dp, BrandBlue700),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("Review your airtime purchase", style = MaterialTheme.typography.titleLarge)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Network", style = MaterialTheme.typography.bodySmall)
                                    Text(quote.serviceName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Recipient", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        quote.beneficiary,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Airtime value", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        MoneyFormatter.formatKobo(quote.amountKobo),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                    )
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Service fee", style = MaterialTheme.typography.bodySmall)
                                    Text("₦0.00", style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily))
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
                                    label = { Text("Confirm with account password") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().testTag("airtime_confirm_password_input"),
                                    shape = MaterialTheme.shapes.medium,
                                )
                                OutlinedButton(
                                    onClick = {
                                        onSavePreviewOrder(quote, confirmPassword) {
                                            confirmPassword = ""
                                        }
                                    },
                                    enabled = !state.busy && confirmPassword.isNotEmpty(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("airtime_confirm_preview_button"),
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

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun NetworkSelectorGrid(
    networks: List<VtuService>,
    selectedServiceId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (pair in networks.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (service in pair) {
                    val (brandBg, brandText) = airtimeBrandColors(service.id)
                    val isSelected = selectedServiceId == service.id
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clickable { onSelect(service.id) }
                            .testTag("airtime_network_${service.id}"),
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) brandBg else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) brandBg else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) brandText.copy(alpha = 0.18f) else brandBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = service.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) brandText else brandText,
                                    )
                                }
                                Text(
                                    text = service.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) brandText else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "${service.name} selected",
                                    tint = brandText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AirtimeAmountFields(
    amountInput: String,
    isError: Boolean,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PayquickCatalog.airtimePresetsNaira.forEach { preset ->
                val selected = amountInput == preset.toString()
                FilterChip(
                    selected = selected,
                    onClick = { onAmountChange(preset.toString()) },
                    label = {
                        Text(
                            text = MoneyFormatter.formatWholeNaira(preset),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlue50,
                        selectedLabelColor = BrandBlue700,
                    ),
                    modifier = Modifier.testTag("airtime_preset_$preset"),
                )
            }
        }

        OutlinedTextField(
            value = amountInput,
            onValueChange = { input -> onAmountChange(input.filter { it.isDigit() }.take(6)) },
            label = { Text("Enter amount") },
            placeholder = { Text("100 – 200,000") },
            prefix = {
                Text(
                    text = "₦ ",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = BrandBlue700,
                )
            },
            trailingIcon = {
                if (amountInput.isNotEmpty()) {
                    IconButton(onClick = { onAmountChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear amount")
                    }
                }
            },
            isError = isError,
            supportingText = {
                Text(
                    text = if (isError) {
                        stringResource(R.string.error_min_airtime)
                    } else {
                        "Whole naira amount · Min ₦100 · Max ₦200,000"
                    },
                )
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("airtime_amount_input"),
            shape = MaterialTheme.shapes.medium,
        )
    }
}
