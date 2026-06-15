package com.example.currencyconverterapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val FxGold = Color(0xFFC5A059)
val FxSuccess = Color(0xFF2ECC71)

data class FxPalette(
    val navy: Color,
    val background: Color,
    val inputBg: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val cardBorder: Color,
    val navInactive: Color,
    val goldLight: Color,
    val refreshBorder: Color,
    val divider: Color,
    val successBg: Color,
    val successBorder: Color,
    val swapGlow: Color,
    val surface: Color,
    val brandNavy: Color,
) {
    companion object {
        val Light = FxPalette(
            navy = Color(0xFF1A2B56),
            background = Color(0xFFF2F4F7),
            inputBg = Color(0xFFEBF0F5),
            textSecondary = Color(0xFF8B95A5),
            textMuted = Color(0xFFA8B0BC),
            cardBorder = Color(0xFFE8ECF1),
            navInactive = Color(0xFF9AA3B2),
            goldLight = Color(0xFFF5EDD8),
            refreshBorder = Color(0xFFE0E4EA),
            divider = Color(0xFFE2E6EC),
            successBg = Color(0xFFE8F8EF),
            successBorder = Color(0xFFB8E6CC),
            swapGlow = Color(0x40C5A059),
            surface = Color.White,
            brandNavy = Color(0xFF1A2B56),
        )

        val Dark = FxPalette(
            navy = Color(0xFFE8ECF1),
            background = Color(0xFF0F1729),
            inputBg = Color(0xFF1A2744),
            textSecondary = Color(0xFF9AA8BC),
            textMuted = Color(0xFF6B7A90),
            cardBorder = Color(0xFF2A3D5C),
            navInactive = Color(0xFF5C6B80),
            goldLight = Color(0xFF2A2418),
            refreshBorder = Color(0xFF2A3D5C),
            divider = Color(0xFF2A3D5C),
            successBg = Color(0xFF142A1E),
            successBorder = Color(0xFF1E4D35),
            swapGlow = Color(0x40C5A059),
            surface = Color(0xFF1A2B48),
            brandNavy = Color(0xFF1A2B56),
        )
    }
}

val LocalFxPalette = staticCompositionLocalOf { FxPalette.Light }

private val palette: FxPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalFxPalette.current

val FxNavy: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.navy

val FxBackground: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.background

val FxInputBg: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.inputBg

val FxTextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.textSecondary

val FxTextMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.textMuted

val FxCardBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.cardBorder

val FxNavInactive: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.navInactive

val FxGoldLight: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.goldLight

val FxRefreshBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.refreshBorder

val FxDivider: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.divider

val FxSuccessBg: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.successBg

val FxSuccessBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.successBorder

val FxSwapGlow: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.swapGlow

val FxSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.surface

val FxBrandNavy: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.brandNavy
