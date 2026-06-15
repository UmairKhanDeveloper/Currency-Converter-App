package com.example.currencyconverterapp.presentataion.screens.rates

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
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.currencyconverterapp.data.repository.RateItem
import com.example.currencyconverterapp.presentataion.components.FxStaggeredEntrance
import com.example.currencyconverterapp.presentataion.components.fxLazyItemEntrance
import com.example.currencyconverterapp.presentataion.components.fxPressScale
import com.example.currencyconverterapp.presentataion.components.rememberFxRefreshRotation
import com.example.currencyconverterapp.ui.theme.FxBackground
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxInputBg
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSuccess
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary
import com.example.currencyconverterapp.viewmodel.FxViewModel

private val FxError = Color(0xFFE74C3C)

private val bodyFont = FontFamily.SansSerif
private val monoFont = FontFamily.Monospace

@Composable
@Suppress("UNUSED_PARAMETER")
fun Rates(navController: NavController, viewModel: FxViewModel) {
    val fxState by viewModel.state.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    val rateItems = remember(fxState.usdRates, fxState.previousUsdRates) {
        viewModel.getRateItems()
    }

    val filteredRates = remember(searchQuery, rateItems) {
        if (searchQuery.isBlank()) {
            rateItems
        } else {
            val query = searchQuery.trim().lowercase()
            rateItems.filter { item ->
                item.currencyCode.lowercase().contains(query) ||
                    item.currencyName.lowercase().contains(query) ||
                    item.countryCode.lowercase().contains(query)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FxBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header_title") {
            FxStaggeredEntrance(index = 0) {
                RatesHeader(
                    isRefreshing = fxState.isRefreshing,
                    onRefresh = { viewModel.refreshRates() }
                )
            }
        }
        item(key = "header_subtitle") {
            FxStaggeredEntrance(index = 1) {
                val subtitle = when {
                    fxState.error != null -> fxState.error ?: "Error loading rates"
                    rateItems.isEmpty() -> "Loading rates..."
                    else -> "${rateItems.size} pairs • vs USD"
                }
                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = {
                        fadeIn(tween(280, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "ratesSubtitle"
                ) { text ->
                    Text(
                        text = text,
                        fontSize = 13.sp,
                        color = if (fxState.error != null) FxError else FxTextSecondary,
                        fontFamily = monoFont
                    )
                }
            }
        }
        item(key = "search_spacer") {
            Spacer(modifier = Modifier.height(8.dp))
        }
        item(key = "search_bar") {
            FxStaggeredEntrance(index = 2) {
                RatesSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
            }
        }
        item(key = "headers_spacer") {
            Spacer(modifier = Modifier.height(6.dp))
        }
        item(key = "column_headers") {
            FxStaggeredEntrance(index = 3) {
                RatesColumnHeaders()
            }
        }
        itemsIndexed(filteredRates, key = { _, item -> item.currencyCode }) { index, item ->
            RateCard(
                item = item,
                modifier = Modifier.fxLazyItemEntrance(index)
            )
        }
    }
}

@Composable
private fun RatesHeader(
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val refreshRotation = rememberFxRefreshRotation(isRefreshing)
    val refreshInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Live Rates",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = bodyFont
        )
        if (isRefreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = FxGold,
                strokeWidth = 2.dp
            )
        } else {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.fxPressScale(refreshInteraction, pressedScale = 0.88f)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh rates",
                    tint = FxNavy,
                    modifier = Modifier.rotate(refreshRotation)
                )
            }
        }
    }
}

@Composable
private fun RatesSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(FxInputBg)
            .border(1.dp, FxCardBorder, RoundedCornerShape(23.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = FxTextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Search currencies...",
                    fontSize = 14.sp,
                    color = FxTextMuted,
                    fontFamily = bodyFont
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    color = FxNavy,
                    fontFamily = bodyFont
                ),
                singleLine = true,
                cursorBrush = SolidColor(FxNavy)
            )
        }
    }
}

@Composable
private fun RatesColumnHeaders() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "CURRENCY",
            modifier = Modifier.weight(1f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            fontFamily = bodyFont
        )
        Text(
            text = "RATE",
            modifier = Modifier.width(72.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.End,
            fontFamily = bodyFont
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "24H",
            modifier = Modifier.width(58.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.End,
            fontFamily = bodyFont
        )
    }
}

@Composable
private fun RateCard(
    item: RateItem,
    modifier: Modifier = Modifier
) {
    val isPositive = item.changePercent >= 0
    val changeColor = if (isPositive) FxSuccess else FxError
    val changeText = if (isPositive) {
        "+${formatChange(item.changePercent)}%"
    } else {
        "${formatChange(item.changePercent)}%"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FxSurface)
            .border(1.dp, FxCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.countryCode,
            modifier = Modifier.width(28.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = bodyFont
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.currencyCode,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = bodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.currencyName,
                fontSize = 11.sp,
                color = FxTextSecondary,
                fontFamily = bodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = item.rateDisplay,
            modifier = Modifier.width(72.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = monoFont,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            modifier = Modifier.width(58.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPositive) Icons.Outlined.ShowChart else Icons.Default.TrendingDown,
                contentDescription = null,
                tint = changeColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = changeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = changeColor,
                fontFamily = bodyFont,
                maxLines = 1
            )
        }
    }
}

private fun formatChange(value: Double): String {
    val abs = kotlin.math.abs(value)
    return if (abs == abs.toLong().toDouble()) {
        abs.toLong().toString()
    } else {
        String.format("%.1f", abs)
    }
}
