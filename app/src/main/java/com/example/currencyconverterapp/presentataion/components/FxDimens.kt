package com.example.currencyconverterapp.presentataion.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FxDimens(
    val horizontalPadding: Dp,
    val compact: Boolean,
    val isTablet: Boolean,
    val scale: Float,
    val gridColumns: Int,
    val maxContentWidth: Dp,
    val screenTitleSize: TextUnit,
    val screenSubtitleSize: TextUnit,
    val cardRadius: Dp,
    val cardElevation: Dp,
    val searchBarHeight: Dp,
    val searchBarRadius: Dp,
    val iconButtonSize: Dp,
    val sectionSpacing: Dp,
    val listSpacing: Dp,
    val labelSize: TextUnit,
    val bodySize: TextUnit,
    val navHeight: Dp,
)

@Composable
fun rememberFxDimens(): FxDimens {
    val config = LocalConfiguration.current
    val width = config.screenWidthDp
    val height = config.screenHeightDp

    val scale = when {
        width < 320 -> 0.78f
        width < 340 -> 0.82f
        width < 360 -> 0.86f
        width < 380 -> 0.90f
        width < 400 -> 0.94f
        width < 600 -> 1f
        else -> 1.05f
    }
    val compact = width < 380 || height < 700
    val isTablet = width >= 600

    return remember(width, height) {
        FxDimens(
            horizontalPadding = (16f * scale).dp.coerceAtLeast(14.dp),
            compact = compact,
            isTablet = isTablet,
            scale = scale,
            gridColumns = when {
                width >= 840 -> 4
                width >= 600 -> 3
                else -> 2
            },
            maxContentWidth = if (isTablet) 640.dp else Dp.Unspecified,
            screenTitleSize = (24f * scale).sp,
            screenSubtitleSize = (13f * scale).sp,
            cardRadius = if (compact) 14.dp else 16.dp,
            cardElevation = if (compact) 2.dp else 3.dp,
            searchBarHeight = if (compact) 46.dp else 50.dp,
            searchBarRadius = if (compact) 23.dp else 25.dp,
            iconButtonSize = if (compact) 36.dp else 40.dp,
            sectionSpacing = if (compact) 10.dp else 14.dp,
            listSpacing = if (compact) 8.dp else 10.dp,
            labelSize = (10f * scale).sp,
            bodySize = (14f * scale).sp,
            navHeight = if (compact) 68.dp else 72.dp,
        )
    }
}
