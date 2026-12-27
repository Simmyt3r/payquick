package com.aistudio.payquick.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.R
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.DateFormatter
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.domain.VtuCategory
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.WorkspaceSection
import com.aistudio.payquick.ui.components.MessageBanner
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.components.ServiceIconBadge
import com.aistudio.payquick.ui.components.StatusPill
import com.aistudio.payquick.ui.components.WalletHeroCard
import com.aistudio.payquick.ui.components.activityTint
import com.aistudio.payquick.ui.theme.AmberTintBg
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue50
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.MintTintBg
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.MonoFontFamily
import com.aistudio.payquick.ui.theme.RoseTintBg
import com.aistudio.payquick.ui.theme.RoseTintInk
import com.aistudio.payquick.ui.theme.SkyTintBg
import com.aistudio.payquick.ui.theme.SkyTintInk
import com.aistudio.payquick.ui.theme.VioletTintBg
import com.aistudio.payquick.ui.theme.VioletTintInk

@Composable
fun OverviewScreen(
    state: PayquickUiState,
    onToggleBalanceHidden: () -> Unit,
    onNavigate: (WorkspaceSection) -> Unit,
    onOpenVtuCategory: (VtuCategory) -> Unit,
    onOpenReceipt: (ActivityRecord) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val firstName = state.user?.name?.split(" ")?.firstOrNull().orEmpty().ifBlank { "there" }
    val recent = state.activities.take(3)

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
                Text(
                    text = stringResource(R.string.brand_version_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandBlue700,
                )
                Text(
                    text = "Welcome back, $firstName",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "Manage utilities with confidence.",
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

        item {
            WalletHeroCard(
                balanceKobo = state.balanceKobo,
                balanceHidden = state.balanceHidden,
                onToggleHidden = onToggleBalanceHidden,
                onFundClick = { onNavigate(WorkspaceSection.WALLET) },
            )
        }

        // Saved meters summary tile
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(WorkspaceSection.METERS) }
                    .testTag("overview_meters_card"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ServiceIconBadge(Icons.Rounded.Bolt, AmberTintBg, AmberTintInk, 46.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.meters.size} saved ${if (state.meters.size == 1) "meter" else "meters"}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Tap to manage prepaid & postpaid meters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = BrandBlue700,
                    )
                }
            }
        }

        // Quick services grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick services", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickServiceTile(
                        label = "Electricity",
                        icon = Icons.Rounded.Bolt,
                        bg = AmberTintBg,
                        tint = AmberTintInk,
                        onClick = { onNavigate(WorkspaceSection.METERS) },
                        modifier = Modifier.weight(1f).testTag("quick_electricity_tile"),
                    )
                    QuickServiceTile(
                        label = "Airtime",
                        icon = Icons.Rounded.Smartphone,
                        bg = SkyTintBg,
                        tint = SkyTintInk,
                        onClick = { onOpenVtuCategory(VtuCategory.AIRTIME) },
                        modifier = Modifier.weight(1f).testTag("quick_airtime_tile"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickServiceTile(
                        label = "Data bundles",
                        icon = Icons.Rounded.Wifi,
                        bg = VioletTintBg,
                        tint = VioletTintInk,
                        onClick = { onOpenVtuCategory(VtuCategory.DATA) },
                        modifier = Modifier.weight(1f).testTag("quick_data_tile"),
                    )
                    QuickServiceTile(
                        label = "Cable TV",
                        icon = Icons.Rounded.Tv,
                        bg = RoseTintBg,
                        tint = RoseTintInk,
                        onClick = { onOpenVtuCategory(VtuCategory.TV) },
                        modifier = Modifier.weight(1f).testTag("quick_tv_tile"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickServiceTile(
                        label = "Fund wallet",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        bg = MintTintBg,
                        tint = MintTintInk,
                        onClick = { onNavigate(WorkspaceSection.WALLET) },
                        modifier = Modifier.weight(1f).testTag("quick_wallet_tile"),
                    )
                    QuickServiceTile(
                        label = "Activity",
                        icon = Icons.Rounded.ReceiptLong,
                        bg = BrandBlue50,
                        tint = BrandBlue700,
                        onClick = { onNavigate(WorkspaceSection.ACTIVITY) },
                        modifier = Modifier.weight(1f).testTag("quick_activity_tile"),
                    )
                }
            }
        }

        // Recent activity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Recent activity", style = MaterialTheme.typography.titleLarge)
                TextButton(
                    onClick = { onNavigate(WorkspaceSection.ACTIVITY) },
                    modifier = Modifier.testTag("overview_see_all_activity"),
                ) {
                    Text("See all", color = BrandBlue700)
                }
            }
        }

        if (recent.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = BrandBlue700,
                            modifier = Modifier.size(30.dp),
                        )
                        Text("No activity yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Saved quotes and preview transactions will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(recent, key = { it.id }) { record ->
                ActivityRowCard(record = record, onClick = { onOpenReceipt(record) })
            }
        }

        // Informational PQ-AI roadmap card (matches App.tsx line 273 — no active chatbot!)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    ServiceIconBadge(Icons.Rounded.Mic, BrandBlue50, BrandBlue700, 42.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("PQ-AI is on the roadmap", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "PQ-AI will be optional. Ordinary electricity, airtime, data, TV and wallet forms always remain the primary fallback. AI cannot bypass payment authorization.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickServiceTile(
    label: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ServiceIconBadge(icon, bg, tint, 38.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ActivityRowCard(
    record: ActivityRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = activityTint(record.type)
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ServiceIconBadge(tint.icon, tint.background, tint.iconColor, 42.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${record.subtitle} · ${DateFormatter.formatDateTime(record.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                StatusPill(
                    label = record.status,
                    isPositive = record.status.equals("DELIVERED", true) || record.status.equals("CREDITED", true),
                    isWarning = record.status.equals("PREVIEW", true) || record.status.equals("PENDING", true),
                )
            }
            Text(
                text = (if (record.isCredit) "+" else "−") + MoneyFormatter.formatKobo(record.amountKobo),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (record.isCredit) MintTintInk else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
