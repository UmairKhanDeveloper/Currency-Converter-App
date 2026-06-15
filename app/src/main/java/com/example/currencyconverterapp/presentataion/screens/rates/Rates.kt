package com.example.currencyconverterapp.presentataion.screens.rates

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.currencyconverterapp.data.repository.RateItem
import com.example.currencyconverterapp.presentataion.components.FxEmptyState
import com.example.currencyconverterapp.presentataion.components.FxScreenContainer
import com.example.currencyconverterapp.presentataion.components.FxScreenHeader
import com.example.currencyconverterapp.presentataion.components.FxSearchBar
import com.example.currencyconverterapp.presentataion.components.FxStaggeredEntrance
import com.example.currencyconverterapp.presentataion.components.fxLazyItemEntrance
import com.example.currencyconverterapp.presentataion.components.rememberFxDimens
import com.example.currencyconverterapp.ui.theme.FxBodyFont
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxError
import com.example.currencyconverterapp.ui.theme.FxMonoFont
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSuccess
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary
import com.example.currencyconverterapp.viewmodel.FxViewModel

@Composable
@Suppress("UNUSED_PARAMETER")
fun Rates(navController: NavController, viewModel: FxViewModel) {
    val dimens = rememberFxDimens()
    val fxState by viewModel.state.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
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

    val subtitle = when {
        fxState.error != null -> fxState.error ?: "Error loading rates"
        rateItems.isEmpty() -> "Loading rates..."
        else -> "${rateItems.size} pairs • vs USD"
    }

    FxScreenContainer(dimens = dimens) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = dimens.horizontalPadding,
                end = dimens.horizontalPadding,
                top = dimens.horizontalPadding,
                bottom = dimens.horizontalPadding
            ),
            verticalArrangement = Arrangement.spacedBy(dimens.listSpacing)
        ) {
            item(key = "header") {
                FxStaggeredEntrance(index = 0) {
                    FxScreenHeader(
                        title = "Live Rates",
                        subtitle = subtitle,
                        dimens = dimens,
                        subtitleColor = if (fxState.error != null) FxError else FxTextSecondary,
                        isDarkMode = isDarkMode,
                        onToggleTheme = { viewModel.toggleDarkMode() },
                        isRefreshing = fxState.isRefreshing,
                        onRefresh = { viewModel.refreshRates() }
                    )
                }
            }
            item(key = "search") {
                FxStaggeredEntrance(index = 2) {
                    FxSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search currencies...",
                        dimens = dimens
                    )
                }
            }
            if (filteredRates.isEmpty() && searchQuery.isNotBlank()) {
                item(key = "empty_search") {
                    FxEmptyState(
                        icon = Icons.Default.Public,
                        title = "No currencies found",
                        subtitle = "Try a different name or code",
                        dimens = dimens
                    )
                }
            } else {
                item(key = "column_headers") {
                    FxStaggeredEntrance(index = 3) {
                        RatesColumnHeaders(dimens = dimens)
                    }
                }
                itemsIndexed(filteredRates, key = { _, item -> item.currencyCode }) { index, item ->
                    RateCard(
                        item = item,
                        dimens = dimens,
                        modifier = Modifier.fxLazyItemEntrance(index)
                    )
                }
            }
        }
    }
}

@Composable
private fun RatesColumnHeaders(dimens: com.example.currencyconverterapp.presentataion.components.FxDimens) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "CURRENCY",
            modifier = Modifier.weight(1f),
            fontSize = dimens.labelSize,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            fontFamily = FxBodyFont
        )
        Text(
            text = "RATE",
            modifier = Modifier.width(72.dp),
            fontSize = dimens.labelSize,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.End,
            fontFamily = FxBodyFont
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "24H",
            modifier = Modifier.width(58.dp),
            fontSize = dimens.labelSize,
            fontWeight = FontWeight.Bold,
            color = FxTextMuted,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.End,
            fontFamily = FxBodyFont
        )
    }
}

@Composable
private fun RateCard(
    item: RateItem,
    dimens: com.example.currencyconverterapp.presentataion.components.FxDimens,
    modifier: Modifier = Modifier
) {
    val isPositive = item.changePercent >= 0
    val changeColor = if (isPositive) FxSuccess else FxError
    val changeText = if (isPositive) {
        "+${formatChange(item.changePercent)}%"
    } else {
        "${formatChange(item.changePercent)}%"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.cardRadius),
        color = FxSurface,
        shadowElevation = dimens.cardElevation,
        border = androidx.compose.foundation.BorderStroke(1.dp, FxCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.countryCode,
                modifier = Modifier.width(28.dp),
                fontSize = dimens.bodySize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxBodyFont
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.currencyCode,
                    fontSize = dimens.bodySize,
                    fontWeight = FontWeight.Bold,
                    color = FxNavy,
                    fontFamily = FxBodyFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.currencyName,
                    fontSize = (11f * dimens.scale).sp,
                    color = FxTextSecondary,
                    fontFamily = FxBodyFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = item.rateDisplay,
                modifier = Modifier.width(72.dp),
                fontSize = dimens.bodySize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxMonoFont,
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
                    imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = changeText,
                    fontSize = (11f * dimens.scale).sp,
                    fontWeight = FontWeight.Bold,
                    color = changeColor,
                    fontFamily = FxBodyFont,
                    maxLines = 1
                )
            }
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
