package com.example.currencyconverterapp.presentataion.screens.histroy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.currencyconverterapp.data.catalog.CurrencyCatalog
import com.example.currencyconverterapp.data.model.ConversionRecord
import com.example.currencyconverterapp.presentataion.components.FxConfirmDialog
import com.example.currencyconverterapp.presentataion.components.FxEmptyState
import com.example.currencyconverterapp.presentataion.components.FxScreenContainer
import com.example.currencyconverterapp.presentataion.components.FxThemeToggleButton
import com.example.currencyconverterapp.presentataion.components.FxStaggeredEntrance
import com.example.currencyconverterapp.presentataion.components.fxLazyItemEntrance
import com.example.currencyconverterapp.presentataion.components.fxPressScale
import com.example.currencyconverterapp.presentataion.components.rememberFxDimens
import com.example.currencyconverterapp.ui.theme.FxBodyFont
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxError
import com.example.currencyconverterapp.ui.theme.FxErrorBg
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxMonoFont
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

import com.example.currencyconverterapp.viewmodel.FxViewModel

private data class HistoryDisplayItem(
    val id: String,
    val fromCountryCode: String,
    val fromCurrencyCode: String,
    val fromSymbol: String,
    val fromAmount: Double,
    val toCountryCode: String,
    val toCurrencyCode: String,
    val toSymbol: String,
    val toAmount: Double,
    val exchangeRate: Double,
    val timestampMillis: Long
)

private fun ConversionRecord.toDisplayItem(): HistoryDisplayItem {
    val from = CurrencyCatalog.getOrDefault(fromCurrencyCode)
    val to = CurrencyCatalog.getOrDefault(toCurrencyCode)
    return HistoryDisplayItem(
        id = id,
        fromCountryCode = from.countryCode,
        fromCurrencyCode = fromCurrencyCode,
        fromSymbol = from.symbol,
        fromAmount = fromAmount,
        toCountryCode = to.countryCode,
        toCurrencyCode = toCurrencyCode,
        toSymbol = to.symbol,
        toAmount = toAmount,
        exchangeRate = exchangeRate,
        timestampMillis = timestampMillis
    )
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun History(navController: NavController, viewModel: FxViewModel) {
    val dimens = rememberHistoryDimens()
    val fxDimens = rememberFxDimens()
    val fxState by viewModel.state.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val historyItems = remember(fxState.history) {
        fxState.history.map { it.toDisplayItem() }
    }

    val totalVolume = remember(historyItems) {
        historyItems.sumOf { it.fromAmount }
    }
    val lastTimestamp = remember(historyItems) {
        historyItems.maxOfOrNull { it.timestampMillis }
    }

    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        FxConfirmDialog(
            title = "Clear History?",
            message = "Are you sure you want to delete all ${historyItems.size} conversion(s)? This cannot be undone.",
            confirmText = "Yes, Clear",
            dismissText = "No",
            onConfirm = {
                showClearDialog = false
                viewModel.clearHistory()
            },
            onDismiss = { showClearDialog = false }
        )
    }

    FxScreenContainer(dimens = fxDimens) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = fxDimens.horizontalPadding,
                end = fxDimens.horizontalPadding,
                top = fxDimens.horizontalPadding,
                bottom = fxDimens.horizontalPadding
            ),
            verticalArrangement = Arrangement.spacedBy(fxDimens.listSpacing)
        ) {
            item(key = "header") {
                FxStaggeredEntrance(index = 0) {
                    HistoryHeader(
                        dimens = dimens,
                        fxDimens = fxDimens,
                        conversionCount = historyItems.size,
                        isDarkMode = isDarkMode,
                        showClear = historyItems.isNotEmpty(),
                        onToggleTheme = { viewModel.toggleDarkMode() },
                        onClear = { showClearDialog = true }
                    )
                }
            }

            item(key = "summary") {
                AnimatedContent(
                    targetState = historyItems.isNotEmpty(),
                    transitionSpec = {
                        fadeIn(tween(350, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(220))
                    },
                    label = "historySummary"
                ) { hasItems ->
                    if (hasItems) {
                        FxStaggeredEntrance(index = 1) {
                            HistoryStatsRow(
                                dimens = dimens,
                                conversionCount = historyItems.size,
                                lastTimestamp = lastTimestamp,
                                totalVolume = totalVolume
                            )
                        }
                    } else {
                        FxEmptyState(
                            icon = Icons.Default.BarChart,
                            title = "No conversions yet",
                            subtitle = "Convert currencies to see them here",
                            dimens = fxDimens
                        )
                    }
                }
            }

            itemsIndexed(historyItems, key = { _, item -> item.id }) { index, item ->
                HistoryItemCard(
                    item = item,
                    dimens = dimens,
                    cardRadius = fxDimens.cardRadius,
                    modifier = Modifier
                        .animateItem()
                        .fxLazyItemEntrance(index)
                )
            }
        }
    }
}

@Composable
private fun HistoryHeader(
    dimens: HistoryDimens,
    fxDimens: com.example.currencyconverterapp.presentataion.components.FxDimens,
    conversionCount: Int,
    isDarkMode: Boolean,
    showClear: Boolean,
    onToggleTheme: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "History",
                fontSize = dimens.titleSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxBodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$conversionCount conversions",
                fontSize = dimens.subtitleSize,
                color = FxTextSecondary,
                fontFamily = FxMonoFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showClear) {
                val clearInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fxPressScale(clearInteraction, pressedScale = 0.94f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(FxErrorBg)
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = null,
                            onClick = onClear
                        )
                        .padding(
                            horizontal = dimens.clearPaddingH,
                            vertical = dimens.clearPaddingV
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear history",
                        tint = FxError,
                        modifier = Modifier.size(dimens.clearIconSize)
                    )
                    Text(
                        text = "CLEAR",
                        fontSize = dimens.clearTextSize,
                        fontWeight = FontWeight.Bold,
                        color = FxError,
                        letterSpacing = 0.4.sp,
                        fontFamily = FxBodyFont,
                        maxLines = 1
                    )
                }
            }
            FxThemeToggleButton(
                isDarkMode = isDarkMode,
                onToggle = onToggleTheme,
                size = fxDimens.iconButtonSize
            )
        }
    }
}

@Composable
private fun HistoryStatsRow(
    dimens: HistoryDimens,
    conversionCount: Int,
    lastTimestamp: Long?,
    totalVolume: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.statsSpacing)
    ) {
        HistoryStatCard(
            dimens = dimens,
            icon = Icons.Default.BarChart,
            label = "CONVERSIONS",
            value = conversionCount.toString(),
            modifier = Modifier.weight(1f)
        )
        HistoryStatCard(
            dimens = dimens,
            icon = Icons.Default.Schedule,
            label = "LAST",
            value = lastTimestamp?.let { formatTimeAgo(it) } ?: "—",
            modifier = Modifier.weight(1f)
        )
        HistoryStatCard(
            dimens = dimens,
            icon = Icons.Default.TrendingUp,
            label = "VOLUME",
            value = formatVolume(totalVolume),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HistoryStatCard(
    dimens: HistoryDimens,
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.statCardRadius))
            .background(FxSurface)
            .border(1.dp, FxCardBorder, RoundedCornerShape(dimens.statCardRadius))
            .padding(
                horizontal = dimens.statCardPaddingH,
                vertical = dimens.statCardPaddingV
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = FxGold,
            modifier = Modifier.size(dimens.statIconSize)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = dimens.statLabelSize,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.5.sp,
            fontFamily = FxBodyFont,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = dimens.statValueSize,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = FxBodyFont,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HistoryItemCard(
    item: HistoryDisplayItem,
    dimens: HistoryDimens,
    cardRadius: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val fromAmountText = "${item.fromSymbol}${formatAmount(item.fromAmount)}"
    val toAmountText = "${item.toSymbol}${formatAmount(item.toAmount)}"
    val rateText = "@${formatRate(item.exchangeRate)}"
    val timeAgo = formatTimeAgo(item.timestampMillis)
    val arrowPadding = if (dimens.compact) 4.dp else 8.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cardRadius))
            .background(FxSurface)
            .border(1.dp, FxCardBorder, RoundedCornerShape(cardRadius))
            .padding(
                horizontal = dimens.itemCardPaddingH,
                vertical = dimens.itemCardPaddingV
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.fromCountryCode,
                fontSize = dimens.countryCodeSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxBodyFont,
                maxLines = 1,
                modifier = Modifier.width(if (dimens.compact) 22.dp else 24.dp)
            )
            Text(
                text = "→",
                fontSize = dimens.arrowSize,
                color = FxGold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = arrowPadding)
            )
            Text(
                text = item.toCountryCode,
                fontSize = dimens.countryCodeSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxBodyFont,
                maxLines = 1
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = timeAgo,
                fontSize = dimens.metaSize,
                color = FxTextSecondary,
                fontFamily = FxBodyFont,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fromAmountText,
                fontSize = dimens.amountSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxMonoFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = toAmountText,
                fontSize = dimens.amountSize,
                fontWeight = FontWeight.Bold,
                color = FxGold,
                fontFamily = FxMonoFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = rateText,
                fontSize = dimens.rateSize,
                color = FxTextMuted,
                fontFamily = FxMonoFont,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.width(if (dimens.compact) 64.dp else 72.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = item.fromCurrencyCode,
                fontSize = dimens.currencyCodeSize,
                color = FxTextSecondary,
                fontFamily = FxBodyFont,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = item.toCurrencyCode,
                fontSize = dimens.currencyCodeSize,
                color = FxTextSecondary,
                fontFamily = FxBodyFont,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(if (dimens.compact) 64.dp else 72.dp))
        }
    }
}

private fun formatAmount(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US) as DecimalFormat
    formatter.minimumFractionDigits = if (value % 1.0 == 0.0) 0 else 2
    formatter.maximumFractionDigits = 2
    return formatter.format(value)
}

private fun formatRate(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US) as DecimalFormat
    formatter.minimumFractionDigits = 4
    formatter.maximumFractionDigits = 4
    return formatter.format(value)
}

private fun formatVolume(value: Double): String {
    val absValue = abs(value)
    return when {
        absValue >= 1_000_000 -> String.format(Locale.US, "%.1fM", absValue / 1_000_000)
        absValue >= 1_000 -> String.format(Locale.US, "%.1fK", absValue / 1_000)
        absValue % 1.0 == 0.0 -> absValue.toLong().toString()
        else -> String.format(Locale.US, "%.1f", absValue)
    }
}

private fun formatTimeAgo(timestampMillis: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
    val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
    val days = TimeUnit.MILLISECONDS.toDays(diffMs)

    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> "${days / 7}w ago"
    }
}
