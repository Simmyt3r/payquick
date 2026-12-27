package com.aistudio.payquick.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aistudio.payquick.R
import com.aistudio.payquick.ui.components.PayquickWordmark
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.components.ServiceIconBadge
import com.aistudio.payquick.ui.theme.AmberTintBg
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue100
import com.aistudio.payquick.ui.theme.BrandBlue50
import com.aistudio.payquick.ui.theme.BrandBlue500
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.BrandNavyDeep
import com.aistudio.payquick.ui.theme.MintTintBg
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.ReceiptTintBg
import com.aistudio.payquick.ui.theme.ReceiptTintInk
import com.aistudio.payquick.ui.theme.RoseTintBg
import com.aistudio.payquick.ui.theme.RoseTintInk
import com.aistudio.payquick.ui.theme.SkyTintBg
import com.aistudio.payquick.ui.theme.SkyTintInk
import com.aistudio.payquick.ui.theme.VioletTintBg
import com.aistudio.payquick.ui.theme.VioletTintInk

private data class LandingService(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val bg: Color,
    val tint: Color,
)

private val landingServices = listOf(
    LandingService(Icons.Rounded.Smartphone, "Airtime", "Top up MTN, Airtel, Glo and 9mobile with a familiar checkout.", SkyTintBg, SkyTintInk),
    LandingService(Icons.Rounded.Wifi, "Data bundles", "Compare network plans and confirm amounts before you pay.", VioletTintBg, VioletTintInk),
    LandingService(Icons.Rounded.Bolt, "Electricity", "Manage prepaid meters and manual STS token entry anytime.", AmberTintBg, AmberTintInk),
    LandingService(Icons.Rounded.Tv, "Cable TV", "DStv, GOtv and StarTimes packages with account checks.", RoseTintBg, RoseTintInk),
    LandingService(Icons.Rounded.AccountBalanceWallet, "Wallet", "Track your verified ledger balance in one place.", MintTintBg, MintTintInk),
    LandingService(Icons.Rounded.ReceiptLong, "Receipts", "Keep references and provider-confirmed statuses together.", ReceiptTintBg, ReceiptTintInk),
)

private val landingFaqs = listOf(
    "Do I need AI to buy airtime or electricity?" to
        "No. Regular form-based payments are the default. PQ-AI will be an optional future convenience.",
    "Can I still use an electricity token manually?" to
        "Yes. When remote loading isn't supported or verified, the standard path is to retrieve the provider-issued token and enter it on your meter's CIU.",
    "Is Payquick 2.0 accepting live payments now?" to
        "Not yet. This version is in development and provider testing. We will not describe test transactions as completed live payments.",
    "How will I know whether a purchase succeeded?" to
        "Your transaction history and receipt show the provider-confirmed status. Uncertain responses stay pending or under review rather than silently charging again.",
)

@Composable
fun WelcomeScreen(
    onSignIn: () -> Unit,
    onGetStarted: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_payquick_hero)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 32.dp,
                start = 20.dp,
                end = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PayquickWordmark(logoSize = 36.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onSignIn,
                            modifier = Modifier.testTag("welcome_sign_in_top"),
                        ) {
                            Text(
                                text = stringResource(R.string.action_sign_in),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Hero card with generated abstract wave artwork
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 2.dp,
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_payquick_hero,
                                contentDescription = stringResource(R.string.cd_hero_art),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.85f)),
                                        ),
                                    ),
                            )
                            Surface(
                                shape = CircleShape,
                                color = BrandBlue50,
                                border = BorderStroke(1.dp, BrandBlue100),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(BrandBlue500),
                                    )
                                    Text(
                                        text = stringResource(R.string.hero_eyebrow),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandBlue700,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.hero_headline_top) + "\n" +
                                    stringResource(R.string.hero_headline_accent),
                                style = MaterialTheme.typography.displaySmall.copy(fontSize = 33.sp, lineHeight = 38.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.hero_lead),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onGetStarted,
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_get_started_button"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue500),
                            ) {
                                Text(stringResource(R.string.hero_explore_cta), style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.size(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = onSignIn,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("welcome_sign_in_button"),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Text(stringResource(R.string.action_sign_in), color = BrandBlue700)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TrustChip(Icons.Rounded.CheckCircle, "VTU checkout", Modifier.weight(1f))
                                TrustChip(Icons.Rounded.Shield, "Confirmations", Modifier.weight(1f))
                                TrustChip(Icons.Rounded.ReceiptLong, "Receipts", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item { PreviewBanner() }

            // Everyday Essentials grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "EVERYDAY ESSENTIALS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = BrandBlue500,
                    )
                    Text(
                        text = "Everything you pay for, together.",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    for (pair in landingServices.chunked(2)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            for (service in pair) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ServiceIconBadge(service.icon, service.bg, service.tint, size = 44.dp)
                                        Text(
                                            text = service.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = service.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 18.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Three steps card
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "SIMPLE BY DESIGN",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = BrandBlue500,
                        )
                        Text("Three steps. That's it.", style = MaterialTheme.typography.headlineMedium)
                        StepRow("01", "Choose a service", "Select electricity, airtime, mobile data or a TV subscription.")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        StepRow("02", "Review the details", "Verify your recipient, meter or smartcard and total amount.")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        StepRow("03", "Confirm securely", "Authorize your purchase and keep its reference for tracking.")
                    }
                }
            }

            // Navy contrast section: Standard checkout vs optional PQ-AI roadmap
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = BrandNavyDeep,
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "BUILT AROUND REAL LIFE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = Color(0xFF93C5FD),
                        )
                        Text(
                            text = "Smart when you want it. Simple when you don't.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "Standard utility forms stay front and center. Manual electricity token entry is always available.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1),
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = Color.White,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ServiceIconBadge(Icons.Rounded.Smartphone, BrandBlue50, BrandBlue700, 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Normal VTU checkout", style = MaterialTheme.typography.titleSmall, color = BrandNavyDeep)
                                    Text("Select · Review · Confirm", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                                }
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MintTintInk)
                            }
                        }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ServiceIconBadge(Icons.Rounded.AutoAwesome, Color.White.copy(alpha = 0.14f), Color(0xFF93C5FD), 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PQ-AI assistant", style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text("Optional future roadmap", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBFDBFE))
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.14f)) {
                                    Text(
                                        "Planned",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expandable FAQs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "GOOD TO KNOW",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = BrandBlue500,
                    )
                    Text("A few things worth knowing.", style = MaterialTheme.typography.headlineMedium)
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column {
                            landingFaqs.forEachIndexed { idx, (question, answer) ->
                                FaqItem(question = question, answer = answer)
                                if (idx < landingFaqs.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }
            }

            // Footer
            item {
                Text(
                    text = "Payquick 2.0 · Currently in development preview",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun TrustChip(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = BrandBlue500, modifier = Modifier.size(15.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StepRow(number: String, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BrandBlue50),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue700,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = question,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = BrandBlue500,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = answer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
                lineHeight = 19.sp,
            )
        }
    }
}
