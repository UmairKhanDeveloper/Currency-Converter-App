package com.example.currencyconverterapp.presentataion.screens.convert

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.currencyconverterapp.presentataion.components.CurrencyPickerSheet
import com.example.currencyconverterapp.presentataion.components.CurrencyPickerTarget
import com.example.currencyconverterapp.presentataion.components.FxStaggeredEntrance
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.currencyconverterapp.data.model.CurrencyInfo
import com.example.currencyconverterapp.presentataion.navigation.Screens
import com.example.currencyconverterapp.viewmodel.FxViewModel
import androidx.navigation.NavController
import com.example.currencyconverterapp.ui.theme.FxBackground
import com.example.currencyconverterapp.ui.theme.FxBrandNavy
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxDivider
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxInputBg
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxRefreshBorder
import com.example.currencyconverterapp.ui.theme.FxSuccess
import com.example.currencyconverterapp.ui.theme.FxSuccessBg
import com.example.currencyconverterapp.ui.theme.FxSuccessBorder
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxSwapGlow
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─────────────────────────────────────────────
// Data
// ─────────────────────────────────────────────

private val amountFont = FontFamily.Monospace
private val bodyFont = FontFamily.SansSerif

// ─────────────────────────────────────────────
// Root screen
// ─────────────────────────────────────────────

@Composable
@Suppress("UNUSED_PARAMETER")
fun Convert(navController: NavController, viewModel: FxViewModel) {
    val dimens = rememberConvertDimens()
    val fxState by viewModel.state.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    var fromCurrency by remember { mutableStateOf(viewModel.getCurrency("USD")) }
    var toCurrency by remember { mutableStateOf(viewModel.getCurrency("PKR")) }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var amountText by remember { mutableStateOf("") }
    var selectedQuickAmount by remember { mutableIntStateOf(-1) }
    var swapTrigger by remember { mutableIntStateOf(0) }
    var pickerTarget by remember { mutableStateOf<CurrencyPickerTarget?>(null) }

    val convertedAmount = remember(amount, fromCurrency, toCurrency, fxState.usdRates) {
        viewModel.convert(amount, fromCurrency.code, toCurrency.code)
    }

    val exchangeRate = remember(fromCurrency, toCurrency, fxState.usdRates) {
        viewModel.getExchangeRate(fromCurrency.code, toCurrency.code)
    }

    val displayedConvertedAmount = if (amountText.isNotBlank()) convertedAmount else null

    val changePercent = remember(toCurrency, fxState.usdRates, fxState.previousUsdRates) {
        viewModel.getChangePercent(toCurrency.code)
    }

    val liveTime = remember(fxState.lastUpdatedMillis) {
        if (fxState.lastUpdatedMillis > 0L) {
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(fxState.lastUpdatedMillis))
        } else {
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        }
    }

    val availableCurrencies = remember(fxState.usdRates) {
        viewModel.getAvailableCurrencies()
    }

    pickerTarget?.let { target ->
        CurrencyPickerSheet(
            target = target,
            currencies = availableCurrencies,
            selectedCode = when (target) {
                CurrencyPickerTarget.FROM -> fromCurrency.code
                CurrencyPickerTarget.TO -> toCurrency.code
            },
            onDismiss = { pickerTarget = null },
            onSelect = { selected ->
                when (target) {
                    CurrencyPickerTarget.FROM -> fromCurrency = selected
                    CurrencyPickerTarget.TO -> toCurrency = selected
                }
                pickerTarget = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FxBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimens.horizontalPadding)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        FxStaggeredEntrance(index = 0) {
            FxTopBar(
                dimens = dimens,
                isDarkMode = isDarkMode,
                onToggleTheme = { viewModel.toggleDarkMode() }
            )
        }
        Spacer(modifier = Modifier.height(if (dimens.compact) 14.dp else 18.dp))
        FxStaggeredEntrance(index = 1) {
            HeaderSection(
                dimens = dimens,
                liveTime = liveTime,
                isRefreshing = fxState.isRefreshing,
                onRefresh = { viewModel.refreshRates() }
            )
        }
        if (fxState.error != null && fxState.usdRates.isEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FxStaggeredEntrance(index = 2) {
                Text(
                    text = fxState.error ?: "",
                    fontSize = dimens.subtitleSize,
                    color = Color(0xFFE74C3C),
                    fontFamily = bodyFont
                )
            }
        }
        Spacer(modifier = Modifier.height(if (dimens.compact) 12.dp else 14.dp))
        FxStaggeredEntrance(index = 3) {
            LiveRateBanner(
                dimens = dimens,
                fromCode = fromCurrency.code,
                toCode = toCurrency.code,
                rate = exchangeRate,
                changePercent = changePercent
            )
        }
        Spacer(modifier = Modifier.height(if (dimens.compact) 14.dp else 18.dp))
        FxStaggeredEntrance(index = 4) {
            ConversionCard(
                dimens = dimens,
                fromCurrency = fromCurrency,
                toCurrency = toCurrency,
                amountText = amountText,
                convertedAmount = displayedConvertedAmount,
                swapTrigger = swapTrigger,
                isFromSaved = viewModel.isSaved(fromCurrency.code),
                isToSaved = viewModel.isSaved(toCurrency.code),
                onAmountChange = { text ->
                    amountText = text.filter { it.isDigit() || it == '.' }
                    amount = amountText.toDoubleOrNull() ?: 0.0
                    selectedQuickAmount = -1
                },
                onSwap = {
                    val temp = fromCurrency
                    fromCurrency = toCurrency
                    toCurrency = temp
                    swapTrigger++
                },
                onFromCurrencyClick = { pickerTarget = CurrencyPickerTarget.FROM },
                onToCurrencyClick = { pickerTarget = CurrencyPickerTarget.TO },
                onToggleFromSaved = { viewModel.toggleSavedCurrency(fromCurrency.code) },
                onToggleToSaved = { viewModel.toggleSavedCurrency(toCurrency.code) }
            )
        }
        Spacer(modifier = Modifier.height(if (dimens.compact) 14.dp else 18.dp))
        FxStaggeredEntrance(index = 5) {
            QuickSelectSection(
                dimens = dimens,
                selectedAmount = selectedQuickAmount,
                onSelect = { value ->
                    selectedQuickAmount = value
                    amount = value.toDouble()
                    amountText = value.toString()
                }
            )
        }
        Spacer(modifier = Modifier.height(if (dimens.compact) 12.dp else 14.dp))
        FxStaggeredEntrance(index = 6) {
            ConvertButton(
                dimens = dimens,
                enabled = fxState.usdRates.isNotEmpty() && amountText.isNotBlank() && amount > 0.0,
                onClick = {
                    viewModel.saveConversion(
                        fromCode = fromCurrency.code,
                        toCode = toCurrency.code,
                        fromAmount = amount,
                        toAmount = convertedAmount,
                        exchangeRate = exchangeRate
                    )
                    navController.navigate(Screens.History.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

// ─────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────

@Composable
private fun FxTopBar(
    dimens: ConvertDimens,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.logoSize)
                    .shadow(3.dp, RoundedCornerShape(10.dp))
                    .background(FxBrandNavy, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "FXPro Logo",
                    tint = Color.White,
                    modifier = Modifier.size(dimens.logoSize * 0.55f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "FX",
                        fontSize = dimens.brandSize,
                        fontWeight = FontWeight.Bold,
                        color = FxNavy,
                        fontFamily = bodyFont
                    )
                    Text(
                        text = "Pro",
                        fontSize = dimens.brandSize,
                        fontWeight = FontWeight.Bold,
                        color = FxGold,
                        fontFamily = bodyFont
                    )
                }
                Text(
                    text = "LIVE RATES",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = FxTextMuted,
                    letterSpacing = 1.sp,
                    fontFamily = bodyFont
                )
            }
        }
        Box(
            modifier = Modifier
                .size(if (dimens.compact) 34.dp else 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FxInputBg, RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggleTheme
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isDarkMode) "Switch to light mode" else "Switch to dark mode",
                tint = FxGold,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Header
// ─────────────────────────────────────────────

@Composable
private fun HeaderSection(
    dimens: ConvertDimens,
    liveTime: String,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val refreshRotation by animateFloatAsState(
        targetValue = if (isRefreshing) 360f else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "refreshRotation"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Currency Converter",
                modifier = Modifier.weight(1f),
                fontSize = dimens.titleSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                lineHeight = dimens.titleLineHeight,
                fontFamily = bodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            val interactionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, FxRefreshBorder, RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onRefresh
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = FxGold,
                    modifier = Modifier
                        .size(15.dp)
                        .rotate(refreshRotation)
                )
                Text(
                    text = "REFRESH",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = FxGold,
                    letterSpacing = 0.6.sp,
                    fontFamily = bodyFont
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Live • $liveTime",
            fontSize = dimens.subtitleSize,
            color = FxTextSecondary,
            fontFamily = bodyFont
        )
    }
}

// ─────────────────────────────────────────────
// Live Rate Banner
// ─────────────────────────────────────────────

@Composable
private fun LiveRateBanner(
    dimens: ConvertDimens,
    fromCode: String,
    toCode: String,
    rate: Double,
    changePercent: Double
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FxSuccessBg)
            .border(1.dp, FxSuccessBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = if (dimens.compact) 10.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ShowChart,
                contentDescription = null,
                tint = FxSuccess,
                modifier = Modifier
                    .size(18.dp)
                    .scale(pulseScale)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "1 $fromCode = ${DecimalFormat("#0.0000").format(rate)} $toCode",
                modifier = Modifier.weight(1f),
                fontSize = dimens.bannerTextSize,
                fontWeight = FontWeight.SemiBold,
                color = FxNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = bodyFont
            )
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val isPositive = changePercent >= 0
                val changeColor = if (isPositive) FxSuccess else Color(0xFFE74C3C)
                Icon(
                    imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${if (isPositive) "+" else if (changePercent < 0) "" else ""}${String.format("%.2f", changePercent)}%",
                    fontSize = dimens.bannerTextSize,
                    fontWeight = FontWeight.Bold,
                    color = changeColor,
                    maxLines = 1,
                    fontFamily = bodyFont
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Conversion Card
// ─────────────────────────────────────────────

@Composable
private fun ConversionCard(
    dimens: ConvertDimens,
    fromCurrency: CurrencyInfo,
    toCurrency: CurrencyInfo,
    amountText: String,
    convertedAmount: Double?,
    swapTrigger: Int,
    isFromSaved: Boolean,
    isToSaved: Boolean,
    onAmountChange: (String) -> Unit,
    onSwap: () -> Unit,
    onFromCurrencyClick: () -> Unit,
    onToCurrencyClick: () -> Unit,
    onToggleFromSaved: () -> Unit,
    onToggleToSaved: () -> Unit
) {
    var swapRotation by remember { mutableStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapRotation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swapRotation"
    )

    LaunchedEffect(swapTrigger) {
        if (swapTrigger > 0) swapRotation += 180f
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.cardRadius),
        color = FxSurface,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, FxCardBorder)
    ) {
        Column(modifier = Modifier.padding(dimens.cardPadding)) {

            // FROM currency selector
            AnimatedContent(
                targetState = fromCurrency,
                transitionSpec = {
                    (slideInVertically { -it } + fadeIn()) togetherWith
                            (slideOutVertically { it } + fadeOut())
                },
                label = "fromCurrency"
            ) { currency ->
                CurrencySection(
                    dimens = dimens,
                    label = "FROM",
                    currency = currency,
                    isSaved = isFromSaved,
                    onCurrencyClick = onFromCurrencyClick,
                    onToggleSaved = onToggleFromSaved
                )
            }

            Spacer(modifier = Modifier.height(dimens.sectionGap))

            // Amount input
            AmountInputField(
                dimens = dimens,
                symbol = fromCurrency.symbol,
                amountText = amountText,
                onAmountChange = onAmountChange
            )

            // Swap divider — button straddles the horizontal line
            SwapDivider(
                dimens = dimens,
                rotation = animatedRotation,
                onClick = onSwap
            )

            // TO currency selector
            AnimatedContent(
                targetState = toCurrency,
                transitionSpec = {
                    (slideInVertically { it } + fadeIn()) togetherWith
                            (slideOutVertically { -it } + fadeOut())
                },
                label = "toCurrency"
            ) { currency ->
                CurrencySection(
                    dimens = dimens,
                    label = "TO",
                    currency = currency,
                    isSaved = isToSaved,
                    onCurrencyClick = onToCurrencyClick,
                    onToggleSaved = onToggleToSaved
                )
            }

            Spacer(modifier = Modifier.height(dimens.sectionGap))

            // Converted amount output
            ConvertedAmountDisplay(
                dimens = dimens,
                symbol = toCurrency.symbol,
                amount = convertedAmount
            )
        }
    }
}

// ─────────────────────────────────────────────
// Swap Divider  ← FIXED: button properly centred on the divider line
// ─────────────────────────────────────────────

@Composable
private fun SwapDivider(
    dimens: ConvertDimens,
    rotation: Float,
    onClick: () -> Unit
) {
    // Total outer diameter of the swap button
    val outerDiameter = dimens.swapSize + dimens.swapRingWidth * 2

    // We give the zone exactly the outer diameter so the button sits flush
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(outerDiameter),
        contentAlignment = Alignment.Center
    ) {
        // Thin horizontal divider line — centred inside the zone
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(FxDivider)
        )
        // Swap button on top, z-index so it draws above the line
        SwapButton(
            dimens = dimens,
            rotation = rotation,
            onClick = onClick,
            modifier = Modifier.zIndex(1f)
        )
    }
}

// ─────────────────────────────────────────────
// Currency Section
// ─────────────────────────────────────────────

@Composable
private fun CurrencySection(
    dimens: ConvertDimens,
    label: String,
    currency: CurrencyInfo,
    isSaved: Boolean,
    onCurrencyClick: () -> Unit,
    onToggleSaved: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = dimens.labelSize,
                fontWeight = FontWeight.Medium,
                color = FxTextMuted,
                letterSpacing = 1.2.sp,
                fontFamily = bodyFont
            )
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Favorite",
                tint = if (isSaved) FxGold else FxTextMuted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleSaved
                    )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (dimens.compact) 58.dp else 64.dp)
                .clip(RoundedCornerShape(dimens.fieldRadius))
                .background(FxInputBg)
                .clickable(onClick = onCurrencyClick)
                .padding(horizontal = dimens.fieldPaddingH),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CountryBadge(dimens = dimens, code = currency.countryCode)
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currency.code,
                    fontSize = dimens.currencyCodeSize,
                    fontWeight = FontWeight.Bold,
                    color = FxNavy,
                    maxLines = 1,
                    fontFamily = bodyFont
                )
                Text(
                    text = currency.name,
                    fontSize = dimens.currencyNameSize,
                    color = FxTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = bodyFont
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select currency",
                tint = FxTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────
// Country Badge
// ─────────────────────────────────────────────

@Composable
private fun CountryBadge(dimens: ConvertDimens, code: String) {
    Box(
        modifier = Modifier
            .size(dimens.badgeSize)
            .clip(RoundedCornerShape(8.dp))
            .background(FxInputBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = bodyFont
        )
    }
}

// ─────────────────────────────────────────────
// Amount Input Field
// ─────────────────────────────────────────────

@Composable
private fun AmountInputField(
    dimens: ConvertDimens,
    symbol: String,
    amountText: String,
    onAmountChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (dimens.compact) 54.dp else 60.dp)
            .clip(RoundedCornerShape(dimens.fieldRadius))
            .background(FxInputBg)
            .padding(horizontal = dimens.fieldPaddingH),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = symbol,
            fontSize = dimens.symbolSize,
            fontWeight = FontWeight.Bold,
            color = FxGold,
            fontFamily = bodyFont
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            BasicTextField(
                value = amountText,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = dimens.amountSize,
                    fontWeight = FontWeight.Bold,
                    color = FxNavy,
                    fontFamily = amountFont,
                    textAlign = TextAlign.End
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                cursorBrush = SolidColor(FxGold),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) { innerTextField() }
                }
            )
        }
    }
}

// ─────────────────────────────────────────────
// Converted Amount Display  ← FIXED: safe float→double cast
// ─────────────────────────────────────────────

@Composable
private fun ConvertedAmountDisplay(
    dimens: ConvertDimens,
    symbol: String,
    amount: Double?
) {
    val displayAmount = amount ?: 0.0
    val animatedAmount = remember { Animatable(displayAmount.toFloat()) }

    LaunchedEffect(displayAmount) {
        if (amount != null) {
            animatedAmount.animateTo(
                targetValue = displayAmount.toFloat(),
                animationSpec = tween(700, easing = FastOutSlowInEasing)
            )
        } else {
            animatedAmount.snapTo(0f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.fieldRadius))
            .background(FxInputBg)
            .padding(horizontal = dimens.fieldPaddingH, vertical = dimens.fieldPaddingV)
    ) {
        Text(
            text = "CONVERTED AMOUNT",
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = FxTextMuted,
            letterSpacing = 1.sp,
            fontFamily = bodyFont
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (dimens.compact) 34.dp else 38.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.End
        ) {
            if (amount != null) {
                Text(
                    text = symbol,
                    fontSize = dimens.symbolSize,
                    fontWeight = FontWeight.Bold,
                    color = FxGold,
                    modifier = Modifier.padding(end = 4.dp, bottom = 1.dp),
                    fontFamily = bodyFont
                )
            }
            Text(
                text = if (amount != null) formatCurrency(animatedAmount.value.toDouble()) else "",
                fontSize = dimens.amountSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = amountFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End
            )
        }
    }
}

// ─────────────────────────────────────────────
// Swap Button  ← FIXED: no offset(), size matches dimens.swapZoneHeight
// ─────────────────────────────────────────────

@Composable
private fun SwapButton(
    dimens: ConvertDimens,
    rotation: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "swapPress"
    )

    val outerSize = dimens.swapSize + (dimens.swapRingWidth * 2)

    Box(
        modifier = modifier
            .size(outerSize)
            .scale(pressScale)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = FxSwapGlow,
                spotColor = FxSwapGlow
            )
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // White ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FxSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Gold fill inside the ring
            Box(
                modifier = Modifier
                    .size(dimens.swapSize)
                    .background(FxGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = "Swap currencies",
                    tint = Color.White,
                    modifier = Modifier
                        .size(dimens.swapSize * 0.46f)
                        .rotate(rotation)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
// Quick Select
// ─────────────────────────────────────────────

@Composable
private fun QuickSelectSection(
    dimens: ConvertDimens,
    selectedAmount: Int,
    onSelect: (Int) -> Unit
) {
    val amounts = listOf(100, 500, 1000, 5000, 10000)
    val labels = listOf("100", "500", "1K", "5K", "10K")

    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = FxGold,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "QUICK SELECT",
                fontSize = dimens.labelSize,
                fontWeight = FontWeight.Bold,
                color = FxTextMuted,
                letterSpacing = 1.sp,
                fontFamily = bodyFont
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            amounts.forEachIndexed { index, value ->
                QuickSelectChip(
                    dimens = dimens,
                    label = labels[index],
                    selected = selectedAmount == value,
                    onClick = { onSelect(value) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickSelectChip(
    dimens: ConvertDimens,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "chipPress"
    )
    val bgColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) FxGold else FxInputBg,
        animationSpec = tween(300),
        label = "chipBg"
    )
    val textColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) Color.White else FxNavy,
        animationSpec = tween(300),
        label = "chipText"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .height(if (dimens.compact) 38.dp else 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = dimens.chipTextSize,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            fontFamily = bodyFont
        )
    }
}

// ─────────────────────────────────────────────
// Convert Button
// ─────────────────────────────────────────────

@Composable
private fun ConvertButton(
    dimens: ConvertDimens,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "convertPress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(0.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) FxBrandNavy else FxBrandNavy.copy(alpha = 0.5f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(vertical = if (dimens.compact) 15.dp else 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "CONVERT & SAVE TO HISTORY",
                fontSize = dimens.buttonTextSize,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = bodyFont
            )
        }
    }
}

// ─────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────

private fun formatCurrency(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US) as DecimalFormat
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(value)
}