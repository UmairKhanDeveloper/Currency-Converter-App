package com.example.currencyconverterapp.presentataion.screens.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.currencyconverterapp.data.repository.SavedCurrencyItem
import com.example.currencyconverterapp.presentataion.components.FxEmptyState
import com.example.currencyconverterapp.presentataion.components.FxScreenContainer
import com.example.currencyconverterapp.presentataion.components.FxScreenHeader
import com.example.currencyconverterapp.presentataion.components.FxStaggeredEntrance
import com.example.currencyconverterapp.presentataion.components.fxLazyItemEntrance
import com.example.currencyconverterapp.presentataion.components.fxPressScale
import com.example.currencyconverterapp.presentataion.components.rememberFxDimens
import com.example.currencyconverterapp.ui.theme.FxBackground
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxChipBg
import com.example.currencyconverterapp.ui.theme.FxError
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxGoldLight
import com.example.currencyconverterapp.ui.theme.FxIconButtonBg
import com.example.currencyconverterapp.ui.theme.FxBodyFont
import com.example.currencyconverterapp.ui.theme.FxMonoFont
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSuccess
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary

import com.example.currencyconverterapp.viewmodel.FxViewModel

@Composable
@Suppress("UNUSED_PARAMETER")
fun Saved(navController: NavController, viewModel: FxViewModel) {
    val dimens = rememberFxDimens()
    val savedDimens = rememberSavedDimens()
    val fxState by viewModel.state.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val savedCurrencies = remember(fxState.usdRates, fxState.savedCurrencyCodes) {
        viewModel.getSavedItems()
    }

    FxScreenContainer(dimens = dimens) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(dimens.gridColumns),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = dimens.horizontalPadding,
                end = dimens.horizontalPadding,
                top = dimens.horizontalPadding,
                bottom = dimens.horizontalPadding
            ),
            horizontalArrangement = Arrangement.spacedBy(savedDimens.gridSpacing),
            verticalArrangement = Arrangement.spacedBy(savedDimens.gridSpacing)
        ) {
            item(span = { GridItemSpan(dimens.gridColumns) }) {
                FxStaggeredEntrance(index = 0) {
                    FxScreenHeader(
                        title = "Saved Currencies",
                        subtitle = "${savedCurrencies.size} saved • rates vs USD",
                        dimens = dimens,
                        isDarkMode = isDarkMode,
                        onToggleTheme = { viewModel.toggleDarkMode() }
                    )
                }
            }
            if (savedCurrencies.isEmpty()) {
                item(span = { GridItemSpan(dimens.gridColumns) }) {
                    FxEmptyState(
                        icon = Icons.Default.Star,
                        title = "No saved currencies",
                        subtitle = "Tap the star on Convert to save your favorites",
                        dimens = dimens
                    )
                }
            } else {
                item(span = { GridItemSpan(dimens.gridColumns) }) {
                    FxStaggeredEntrance(index = 1) {
                        SavedHintBanner(dimens = savedDimens)
                    }
                }
                itemsIndexed(savedCurrencies, key = { _, item -> item.id }) { index, item ->
                    SavedCurrencyCard(
                        item = item,
                        dimens = savedDimens,
                        cardElevation = dimens.cardElevation,
                        modifier = Modifier
                            .animateItem()
                            .fxLazyItemEntrance(index),
                        onRemove = {
                            viewModel.removeSavedCurrency(item.currencyCode)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedHintBanner(dimens: SavedDimens) {
    val closeIconId = "closeIcon"
    val closePlaceholder = dimens.bannerCloseSize.value.sp
    val inlineContent = mapOf(
        closeIconId to InlineTextContent(
            Placeholder(
                width = closePlaceholder,
                height = closePlaceholder,
                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
            )
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.bannerCloseSize)
                    .clip(CircleShape)
                    .background(FxChipBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = FxTextMuted,
                    modifier = Modifier.size(dimens.bannerCloseSize * 0.6f)
                )
            }
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(FxGoldLight)
            .padding(
                horizontal = dimens.bannerPaddingH,
                vertical = dimens.bannerPaddingV
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = FxGold,
            modifier = Modifier.size(dimens.bannerIconSize)
        )
        Spacer(modifier = Modifier.width(if (dimens.compact) 6.dp else 10.dp))
        Text(
            text = buildAnnotatedString {
                append("Tap ")
                appendInlineContent(closeIconId, "[x]")
                append(" on any card to remove from favorites")
            },
            inlineContent = inlineContent,
            fontSize = dimens.bannerTextSize,
            lineHeight = dimens.bannerTextSize,
            color = FxTextSecondary,
            fontFamily = FxBodyFont,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.weight(1f, fill = true)
        )
    }
}

@Composable
private fun SavedCurrencyCard(
    item: SavedCurrencyItem,
    dimens: SavedDimens,
    cardElevation: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    onRemove: () -> Unit
) {
    val isPositive = item.changePercent >= 0
    val changeColor = if (isPositive) FxSuccess else FxError
    val changeText = if (isPositive) {
        "+${formatChange(item.changePercent)}%"
    } else {
        "${formatChange(item.changePercent)}%"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.cardMinHeight),
        shape = RoundedCornerShape(dimens.cardRadius),
        color = FxSurface,
        shadowElevation = cardElevation,
        border = androidx.compose.foundation.BorderStroke(1.dp, FxCardBorder)
    ) {
        Box(modifier = Modifier.defaultMinSize(minHeight = dimens.cardMinHeight)) {
            Column(
                modifier = Modifier
                    .matchParentSize()
                    .padding(
                        start = dimens.cardPaddingStart,
                        end = dimens.cardPaddingEnd,
                        top = dimens.cardPaddingTop,
                        bottom = dimens.cardPaddingBottom
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = item.countryCode,
                            fontSize = dimens.countryCodeSize,
                            fontWeight = FontWeight.SemiBold,
                            color = FxNavy,
                            fontFamily = FxBodyFont,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(if (dimens.compact) 4.dp else 6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.currencyCode,
                                fontSize = dimens.currencyCodeSize,
                                fontWeight = FontWeight.Bold,
                                color = FxNavy,
                                fontFamily = FxBodyFont,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.regionName,
                                fontSize = dimens.regionNameSize,
                                color = FxTextSecondary,
                                fontFamily = FxBodyFont,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    val removeInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(dimens.removeButtonSize)
                            .fxPressScale(removeInteraction, pressedScale = 0.85f)
                            .clip(CircleShape)
                            .background(FxIconButtonBg)
                            .clickable(
                                interactionSource = removeInteraction,
                                indication = null,
                                onClick = onRemove
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove from favorites",
                            tint = FxTextMuted,
                            modifier = Modifier.size(dimens.removeIconSize)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (dimens.compact) 10.dp else 14.dp))

                Text(
                    text = item.rateDisplay,
                    fontSize = dimens.rateSize,
                    fontWeight = FontWeight.Bold,
                    color = FxNavy,
                    fontFamily = FxMonoFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = changeColor,
                        modifier = Modifier.size(dimens.trendIconSize)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = changeText,
                        fontSize = dimens.changeSize,
                        fontWeight = FontWeight.Bold,
                        color = changeColor,
                        fontFamily = FxBodyFont,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(changeColor.copy(alpha = 0.45f))
            )
        }
    }
}

private fun formatChange(value: Double): String {
    val abs = kotlin.math.abs(value)
    return if (abs == abs.toLong().toDouble() && abs != 0.0) {
        abs.toLong().toString()
    } else {
        String.format("%.2f", abs)
    }
}
