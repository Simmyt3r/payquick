package com.aistudio.payquick.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.ActivityType
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.ui.PayquickUiState
import com.aistudio.payquick.ui.components.PreviewBanner
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.ErrorBg
import com.aistudio.payquick.ui.theme.ErrorInk
import com.aistudio.payquick.ui.theme.MintTintBg
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.MonoFontFamily

private val activityFilters = listOf("All") + ActivityType.entries.map { it.label }

@Composable
fun ActivityScreen(
    state: PayquickUiState,
    onOpenReceipt: (ActivityRecord) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    val filtered = remember(state.activities, selectedFilter) {
        if (selectedFilter == "All") state.activities
        else state.activities.filter { it.type.label == selectedFilter }
    }

    val totals = remember(state.activities) {
        var funding = 0L
        var spent = 0L
        state.activities.forEach {
            if (it.isCredit) funding += it.amountKobo else spent += it.amountKobo
        }
        funding to spent
    }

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
                Text("Transaction activity", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Tap any entry to view its receipt and reference number.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { PreviewBanner() }

        // Totals summary row (ported from TransactionHistoryScreen.js)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                    color = MintTintBg,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Funding logged", style = MaterialTheme.typography.labelSmall, color = MintTintInk)
                        Text(
                            text = MoneyFormatter.formatKobo(totals.first),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MintTintInk,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                    color = ErrorBg,
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Orders logged", style = MaterialTheme.typography.labelSmall, color = ErrorInk)
                        Text(
                            text = MoneyFormatter.formatKobo(totals.second),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ErrorInk,
                        )
                    }
                }
            }
        }

        // Filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                activityFilters.forEach { label ->
                    FilterChip(
                        selected = selectedFilter == label,
                        onClick = { selectedFilter = label },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("activity_filter_${label.lowercase().replace(" ", "_")}"),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = BrandBlue700,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = if (selectedFilter == "All") "No orders yet" else "No $selectedFilter entries yet",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Preview requests and receipts will appear here after you submit them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { record ->
                ActivityRowCard(record = record, onClick = { onOpenReceipt(record) })
            }
        }
    }
}
