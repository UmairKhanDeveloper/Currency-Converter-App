package com.example.currencyconverterapp.presentataion.screens.histroy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class HistoryDimens(
    val horizontalPadding: Dp,
    val compact: Boolean,
    val titleSize: TextUnit,
    val subtitleSize: TextUnit,
    val clearTextSize: TextUnit,
    val clearIconSize: Dp,
    val clearPaddingH: Dp,
    val clearPaddingV: Dp,
    val statsSpacing: Dp,
    val statCardRadius: Dp,
    val statCardPaddingH: Dp,
    val statCardPaddingV: Dp,
    val statIconSize: Dp,
    val statLabelSize: TextUnit,
    val statValueSize: TextUnit,
    val itemCardRadius: Dp,
    val itemCardPaddingH: Dp,
    val itemCardPaddingV: Dp,
    val countryCodeSize: TextUnit,
    val amountSize: TextUnit,
    val currencyCodeSize: TextUnit,
    val arrowSize: TextUnit,
    val metaSize: TextUnit,
    val rateSize: TextUnit,
    val emptyTitleSize: TextUnit,
    val emptySubtitleSize: TextUnit
)

@Composable
fun rememberHistoryDimens(): HistoryDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp
    val height = config.screenHeightDp

    val scale = when {
        width < 320 -> 0.76f
        width < 340 -> 0.80f
        width < 360 -> 0.84f
        width < 380 -> 0.88f
        width < 400 -> 0.92f
        else -> 1f
    }
    val compact = width < 380 || height < 700

    return remember(width, height) {
        HistoryDimens(
            horizontalPadding = (16f * scale).dp.coerceAtLeast(12.dp),
            compact = compact,
            titleSize = (26f * scale).sp,
            subtitleSize = (13f * scale).sp,
            clearTextSize = maxOf(10f * scale, 8.5f).sp,
            clearIconSize = if (compact) 13.dp else 14.dp,
            clearPaddingH = if (compact) 10.dp else 12.dp,
            clearPaddingV = if (compact) 6.dp else 7.dp,
            statsSpacing = if (compact) 6.dp else 8.dp,
            statCardRadius = if (compact) 12.dp else 14.dp,
            statCardPaddingH = if (compact) 8.dp else 10.dp,
            statCardPaddingV = if (compact) 10.dp else 12.dp,
            statIconSize = if (compact) 14.dp else 16.dp,
            statLabelSize = maxOf(8f * scale, 7f).sp,
            statValueSize = (15f * scale).sp,
            itemCardRadius = if (compact) 14.dp else 16.dp,
            itemCardPaddingH = if (compact) 10.dp else 14.dp,
            itemCardPaddingV = if (compact) 12.dp else 14.dp,
            countryCodeSize = (11f * scale).sp,
            amountSize = (14f * scale).sp,
            currencyCodeSize = (10f * scale).sp,
            arrowSize = (16f * scale).sp,
            metaSize = (10f * scale).sp,
            rateSize = (9f * scale).sp,
            emptyTitleSize = (18f * scale).sp,
            emptySubtitleSize = (13f * scale).sp
        )
    }
}
