package com.example.currencyconverterapp.presentataion.screens.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SavedDimens(
    val horizontalPadding: Dp,
    val gridSpacing: Dp,
    val compact: Boolean,
    val titleSize: TextUnit,
    val subtitleSize: TextUnit,
    val bannerTextSize: TextUnit,
    val bannerPaddingH: Dp,
    val bannerPaddingV: Dp,
    val bannerIconSize: Dp,
    val bannerCloseSize: Dp,
    val cardRadius: Dp,
    val cardPaddingStart: Dp,
    val cardPaddingEnd: Dp,
    val cardPaddingTop: Dp,
    val cardPaddingBottom: Dp,
    val cardMinHeight: Dp,
    val countryCodeSize: TextUnit,
    val currencyCodeSize: TextUnit,
    val regionNameSize: TextUnit,
    val rateSize: TextUnit,
    val changeSize: TextUnit,
    val removeButtonSize: Dp,
    val removeIconSize: Dp,
    val trendIconSize: Dp
)

@Composable
fun rememberSavedDimens(): SavedDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp
    val height = config.screenHeightDp

    val scale = when {
        width < 320 -> 0.78f
        width < 340 -> 0.82f
        width < 360 -> 0.86f
        width < 380 -> 0.90f
        width < 400 -> 0.94f
        else -> 1f
    }
    val compact = width < 380 || height < 700

    return remember(width, height) {
        SavedDimens(
            horizontalPadding = (16f * scale).dp.coerceAtLeast(12.dp),
            gridSpacing = if (compact) 10.dp else 12.dp,
            compact = compact,
            titleSize = (26f * scale).sp,
            subtitleSize = (13f * scale).sp,
            bannerTextSize = maxOf(13f * scale, 9.5f).sp,
            bannerPaddingH = if (compact) 10.dp else 16.dp,
            bannerPaddingV = if (compact) 10.dp else 12.dp,
            bannerIconSize = if (compact) 14.dp else 16.dp,
            bannerCloseSize = if (compact) 16.dp else 18.dp,
            cardRadius = if (compact) 16.dp else 18.dp,
            cardPaddingStart = if (compact) 10.dp else 14.dp,
            cardPaddingEnd = if (compact) 8.dp else 10.dp,
            cardPaddingTop = if (compact) 10.dp else 12.dp,
            cardPaddingBottom = if (compact) 14.dp else 16.dp,
            cardMinHeight = if (compact) 148.dp else 158.dp,
            countryCodeSize = (12f * scale).sp,
            currencyCodeSize = (15f * scale).sp,
            regionNameSize = (11f * scale).sp,
            rateSize = (22f * scale).sp,
            changeSize = (12f * scale).sp,
            removeButtonSize = if (compact) 22.dp else 24.dp,
            removeIconSize = if (compact) 11.dp else 12.dp,
            trendIconSize = if (compact) 13.dp else 14.dp
        )
    }
}
