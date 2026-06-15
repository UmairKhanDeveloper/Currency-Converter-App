package com.example.currencyconverterapp.presentataion.screens.convert

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ConvertDimens(
    val horizontalPadding: Dp,
    val compact: Boolean,
    val titleSize: TextUnit,
    val titleLineHeight: TextUnit,
    val subtitleSize: TextUnit,
    val bannerTextSize: TextUnit,
    val currencyCodeSize: TextUnit,
    val currencyNameSize: TextUnit,
    val amountSize: TextUnit,
    val symbolSize: TextUnit,
    val labelSize: TextUnit,
    val cardPadding: Dp,
    val cardRadius: Dp,
    val fieldRadius: Dp,
    val fieldPaddingH: Dp,
    val fieldPaddingV: Dp,
    val sectionGap: Dp,
    val swapSize: Dp,
    val swapZoneHeight: Dp,
    val swapRingWidth: Dp,
    val badgeSize: Dp,
    val chipTextSize: TextUnit,
    val buttonTextSize: TextUnit,
    val logoSize: Dp,
    val brandSize: TextUnit
)

@Composable
fun rememberConvertDimens(): ConvertDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp
    val height = config.screenHeightDp

    val scale = when {
        width < 340 -> 0.82f
        width < 360 -> 0.86f
        width < 380 -> 0.90f
        width < 400 -> 0.94f
        else -> 1f
    }
    val compact = width < 380 || height < 700
    val swapSize = if (compact) 42.dp else 46.dp
    val swapRingWidth = 3.dp
    val swapZoneHeight = if (compact) 26.dp else 28.dp

    return remember(width, height) {
        ConvertDimens(
            horizontalPadding = (16f * scale).dp.coerceAtLeast(14.dp),
            compact = compact,
            titleSize = (22f * scale).sp,
            titleLineHeight = (28f * scale).sp,
            subtitleSize = (12f * scale).sp,
            bannerTextSize = (12.5f * scale).sp,
            currencyCodeSize = (15f * scale).sp,
            currencyNameSize = (11.5f * scale).sp,
            amountSize = (26f * scale).sp,
            symbolSize = (20f * scale).sp,
            labelSize = (10f * scale).sp,
            cardPadding = if (compact) 14.dp else 18.dp,
            cardRadius = if (compact) 18.dp else 20.dp,
            fieldRadius = 12.dp,
            fieldPaddingH = if (compact) 12.dp else 14.dp,
            fieldPaddingV = if (compact) 12.dp else 14.dp,
            sectionGap = if (compact) 8.dp else 10.dp,
            swapSize = swapSize,
            swapZoneHeight = swapZoneHeight,
            swapRingWidth = swapRingWidth,
            badgeSize = if (compact) 32.dp else 36.dp,
            chipTextSize = (12f * scale).sp,
            buttonTextSize = (12f * scale).sp,
            logoSize = if (compact) 36.dp else 40.dp,
            brandSize = (16f * scale).sp
        )
    }
}