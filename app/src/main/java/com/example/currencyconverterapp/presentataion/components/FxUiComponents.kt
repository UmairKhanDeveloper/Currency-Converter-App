package com.example.currencyconverterapp.presentataion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.currencyconverterapp.ui.theme.FxBackground
import com.example.currencyconverterapp.ui.theme.FxBodyFont
import com.example.currencyconverterapp.ui.theme.FxBrandNavy
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxIconButtonBg
import com.example.currencyconverterapp.ui.theme.FxInputBg
import com.example.currencyconverterapp.ui.theme.FxMonoFont
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxOnBrand
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary

@Composable
fun FxScreenContainer(
    dimens: FxDimens,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(FxBackground)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (dimens.isTablet) {
            Modifier
                .widthIn(max = dimens.maxContentWidth)
                .fillMaxWidth()
        } else {
            Modifier.fillMaxWidth()
        }
        Box(modifier = contentModifier) {
            content()
        }
    }
}

@Composable
fun FxBrandBar(
    dimens: FxDimens,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val logoSize = if (dimens.compact) 36.dp else 40.dp
            Box(
                modifier = Modifier
                    .size(logoSize)
                    .shadow(3.dp, RoundedCornerShape(10.dp))
                    .background(FxBrandNavy, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "FXPro Logo",
                    tint = FxOnBrand,
                    modifier = Modifier.size(logoSize * 0.55f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "FX",
                        fontSize = (16f * dimens.scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = FxNavy,
                        fontFamily = FxBodyFont
                    )
                    Text(
                        text = "Pro",
                        fontSize = (16f * dimens.scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = FxGold,
                        fontFamily = FxBodyFont
                    )
                }
                Text(
                    text = "LIVE RATES",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = FxTextMuted,
                    letterSpacing = 1.sp,
                    fontFamily = FxBodyFont
                )
            }
        }
        FxThemeToggleButton(
            isDarkMode = isDarkMode,
            onToggle = onToggleTheme,
            size = dimens.iconButtonSize
        )
    }
}

@Composable
fun FxThemeToggleButton(
    isDarkMode: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(FxInputBg, RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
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

@Composable
fun FxScreenHeader(
    title: String,
    subtitle: String,
    dimens: FxDimens,
    modifier: Modifier = Modifier,
    isDarkMode: Boolean = false,
    onToggleTheme: (() -> Unit)? = null,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    subtitleColor: androidx.compose.ui.graphics.Color = FxTextSecondary
) {
    val refreshRotation = rememberFxRefreshRotation(isRefreshing)
    val refreshInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = dimens.screenTitleSize,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = FxBodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = dimens.screenSubtitleSize,
                color = subtitleColor,
                fontFamily = FxMonoFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onRefresh != null) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = FxGold,
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(dimens.iconButtonSize)
                            .fxPressScale(refreshInteraction, pressedScale = 0.88f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = FxNavy,
                            modifier = Modifier.rotate(refreshRotation)
                        )
                    }
                }
            }
            if (onToggleTheme != null) {
                FxThemeToggleButton(
                    isDarkMode = isDarkMode,
                    onToggle = onToggleTheme,
                    size = dimens.iconButtonSize
                )
            }
        }
    }
}

@Composable
fun FxSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    dimens: FxDimens,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.searchBarHeight)
            .clip(RoundedCornerShape(dimens.searchBarRadius))
            .background(FxInputBg)
            .border(1.dp, FxCardBorder, RoundedCornerShape(dimens.searchBarRadius))
            .padding(horizontal = if (dimens.compact) 14.dp else 16.dp),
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
                    text = placeholder,
                    fontSize = dimens.bodySize,
                    color = FxTextMuted,
                    fontFamily = FxBodyFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = dimens.bodySize,
                    color = FxNavy,
                    fontFamily = FxBodyFont
                ),
                singleLine = true,
                cursorBrush = SolidColor(FxGold)
            )
        }
    }
}

@Composable
fun FxEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    dimens: FxDimens,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimens.horizontalPadding,
                vertical = if (dimens.compact) 40.dp else 56.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (dimens.compact) 56.dp else 64.dp)
                .clip(CircleShape)
                .background(FxIconButtonBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = FxGold,
                modifier = Modifier.size(if (dimens.compact) 28.dp else 32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            fontSize = (18f * dimens.scale).sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = FxBodyFont,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            fontSize = dimens.screenSubtitleSize,
            color = FxTextSecondary,
            fontFamily = FxBodyFont,
            textAlign = TextAlign.Center,
            lineHeight = (18f * dimens.scale).sp
        )
    }
}
