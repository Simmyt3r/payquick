package com.aistudio.payquick.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.payquick.R
import com.aistudio.payquick.domain.ActivityRecord
import com.aistudio.payquick.domain.ActivityType
import com.aistudio.payquick.domain.DateFormatter
import com.aistudio.payquick.domain.MoneyFormatter
import com.aistudio.payquick.ui.theme.AmberBannerBg
import com.aistudio.payquick.ui.theme.AmberBannerInk
import com.aistudio.payquick.ui.theme.AmberBorder
import com.aistudio.payquick.ui.theme.AmberTintBg
import com.aistudio.payquick.ui.theme.AmberTintInk
import com.aistudio.payquick.ui.theme.BrandBlue400
import com.aistudio.payquick.ui.theme.BrandBlue500
import com.aistudio.payquick.ui.theme.BrandBlue700
import com.aistudio.payquick.ui.theme.BrandNavy
import com.aistudio.payquick.ui.theme.ErrorBg
import com.aistudio.payquick.ui.theme.ErrorBorder
import com.aistudio.payquick.ui.theme.ErrorInk
import com.aistudio.payquick.ui.theme.MintTintBg
import com.aistudio.payquick.ui.theme.MintTintInk
import com.aistudio.payquick.ui.theme.MonoFontFamily
import com.aistudio.payquick.ui.theme.ReceiptTintBg
import com.aistudio.payquick.ui.theme.ReceiptTintInk
import com.aistudio.payquick.ui.theme.RoseTintBg
import com.aistudio.payquick.ui.theme.RoseTintInk
import com.aistudio.payquick.ui.theme.SkyTintBg
import com.aistudio.payquick.ui.theme.SkyTintInk
import com.aistudio.payquick.ui.theme.SuccessBg
import com.aistudio.payquick.ui.theme.SuccessBorder
import com.aistudio.payquick.ui.theme.SuccessInk
import com.aistudio.payquick.ui.theme.VioletTintBg
import com.aistudio.payquick.ui.theme.VioletTintInk

@Composable
fun PayquickLogoMark(
    size: Dp = 38.dp,
    containerColor: Color = BrandBlue500,
    iconTint: Color = Color.White,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = stringResource(R.string.cd_brand_logo),
            tint = iconTint,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}

@Composable
fun PayquickWordmark(
    light: Boolean = false,
    logoSize: Dp = 36.dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PayquickLogoMark(
            size = logoSize,
            containerColor = if (light) Color.White.copy(alpha = 0.2f) else BrandBlue500,
            iconTint = Color.White,
        )
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = if (light) Color.White else MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                ) {
                    append("payquick")
                }
                withStyle(
                    SpanStyle(
                        color = if (light) Color(0xFF93C5FD) else BrandBlue500,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                ) {
                    append(".")
                }
            },
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                letterSpacing = (-0.8).sp,
            ),
        )
    }
}

@Composable
fun PreviewBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = AmberBannerBg,
        border = BorderStroke(1.dp, AmberBorder),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = AmberBannerInk,
                modifier = Modifier.size(18.dp).padding(top = 1.dp),
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(stringResource(R.string.preview_banner_title))
                        append(". ")
                    }
                    append(stringResource(R.string.preview_banner_body))
                },
                style = MaterialTheme.typography.bodySmall,
                color = AmberBannerInk,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
fun MessageBanner(
    text: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) ErrorBg else SuccessBg,
        border = BorderStroke(1.dp, if (isError) ErrorBorder else SuccessBorder),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isError) ErrorInk else SuccessInk,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (isError) ErrorInk else SuccessInk,
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    isPositive: Boolean = false,
    isWarning: Boolean = false,
) {
    val bg = when {
        isPositive -> MintTintBg
        isWarning -> AmberTintBg
        else -> ReceiptTintBg
    }
    val ink = when {
        isPositive -> MintTintInk
        isWarning -> AmberTintInk
        else -> ReceiptTintInk
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WalletHeroCard(
    balanceKobo: Long,
    balanceHidden: Boolean,
    onToggleHidden: () -> Unit,
    onFundClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandNavy, BrandBlue700, BrandBlue400),
                ),
            ),
    ) {
        // Decorative concentric rings drawn with DrawScope dimensions
        Canvas(modifier = Modifier.matchParentSize()) {
            val ringCenter = Offset(size.width * 0.92f, size.height * 0.08f)
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = size.minDimension * 0.72f,
                center = ringCenter,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.09f),
                radius = size.minDimension * 1.02f,
                center = ringCenter,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.12f, size.height * 1.05f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color(0xFFD3E3FF),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Available wallet balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD3E3FF),
                    )
                }
                IconButton(
                    onClick = onToggleHidden,
                    modifier = Modifier.testTag("toggle_balance_button"),
                ) {
                    Icon(
                        imageVector = if (balanceHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(R.string.cd_toggle_balance),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (balanceHidden) "₦ ••••••" else MoneyFormatter.formatKobo(balanceKobo),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Verified ledger balance (preview mode)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC4DAFA),
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onFundClick,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = BrandBlue700,
                ),
                modifier = Modifier.testTag("hero_fund_wallet_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_fund_wallet),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

data class TintStyle(
    val background: Color,
    val iconColor: Color,
    val icon: ImageVector,
)

fun activityTint(type: ActivityType): TintStyle = when (type) {
    ActivityType.FUNDING -> TintStyle(MintTintBg, MintTintInk, Icons.Rounded.AccountBalanceWallet)
    ActivityType.ELECTRICITY -> TintStyle(AmberTintBg, AmberTintInk, Icons.Rounded.Bolt)
    ActivityType.AIRTIME -> TintStyle(SkyTintBg, SkyTintInk, Icons.Rounded.Smartphone)
    ActivityType.DATA -> TintStyle(VioletTintBg, VioletTintInk, Icons.Rounded.Wifi)
    ActivityType.TV -> TintStyle(RoseTintBg, RoseTintInk, Icons.Rounded.Tv)
}

@Composable
fun ServiceIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    iconTint: Color,
    size: Dp = 44.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.50f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptBottomSheet(
    record: ActivityRecord,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    val tint = activityTint(record.type)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ServiceIconBadge(tint.icon, tint.background, tint.iconColor)
                    Column {
                        Text(
                            text = record.type.label + " receipt",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        StatusPill(
                            label = record.status,
                            isPositive = record.status.equals("DELIVERED", ignoreCase = true) ||
                                record.status.equals("CREDITED", ignoreCase = true),
                            isWarning = record.status.equals("PREVIEW", ignoreCase = true) ||
                                record.status.equals("PENDING", ignoreCase = true),
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                }
            }

            Text(
                text = (if (record.isCredit) "+" else "−") + MoneyFormatter.formatKobo(record.amountKobo),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            ReceiptRow("Service", record.title)
            ReceiptRow("Recipient / Meter", record.subtitle)
            ReceiptRow("Reference", record.reference, monospace = true)
            ReceiptRow("Date", DateFormatter.formatDateTime(record.createdAtMillis))

            if (!record.tokenValue.isNullOrBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = BrandNavy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STS ELECTRICITY TOKEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93C5FD),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = record.tokenValue,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = MonoFontFamily,
                                    letterSpacing = 1.5.sp,
                                ),
                                color = Color.White,
                            )
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(record.tokenValue)) },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.action_copy_token),
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = ReceiptTintBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = ReceiptTintInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = record.providerNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = ReceiptTintInk,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("receipt_close_button"),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    monospace: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = if (monospace) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
