package com.example.currencyconverterapp.presentataion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.currencyconverterapp.data.model.CurrencyInfo
import com.example.currencyconverterapp.ui.theme.FxBodyFont
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxDragHandle
import com.example.currencyconverterapp.ui.theme.FxGold
import com.example.currencyconverterapp.ui.theme.FxIconButtonBg
import com.example.currencyconverterapp.ui.theme.FxInputBg
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSelectedBg
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextMuted
import com.example.currencyconverterapp.ui.theme.FxTextSecondary

enum class CurrencyPickerTarget {
    FROM, TO;

    val title: String
        get() = when (this) {
            FROM -> "Select From Currency"
            TO -> "Select To Currency"
        }
}

private val bodyFont = FxBodyFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPickerSheet(
    target: CurrencyPickerTarget,
    currencies: List<CurrencyInfo>,
    selectedCode: String,
    onDismiss: () -> Unit,
    onSelect: (CurrencyInfo) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val config = LocalConfiguration.current
    val compact = config.screenWidthDp < 380
    val horizontalPadding = if (compact) 16.dp else 20.dp

    val filteredCurrencies = remember(searchQuery, currencies) {
        if (searchQuery.isBlank()) {
            currencies
        } else {
            val query = searchQuery.trim().lowercase()
            currencies.filter { currency ->
                currency.code.lowercase().contains(query) ||
                    currency.name.lowercase().contains(query) ||
                    currency.regionName.lowercase().contains(query) ||
                    currency.countryCode.lowercase().contains(query)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FxSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(FxDragHandle)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = target.title,
                        fontSize = if (compact) 20.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FxNavy,
                        fontFamily = bodyFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${currencies.size} currencies available",
                        fontSize = if (compact) 12.sp else 13.sp,
                        color = FxTextSecondary,
                        fontFamily = bodyFont
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(if (compact) 34.dp else 36.dp)
                        .clip(CircleShape)
                        .background(FxIconButtonBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismiss
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = FxTextMuted,
                        modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 14.dp else 16.dp))

            CurrencyPickerSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                modifier = Modifier.padding(horizontal = horizontalPadding),
                compact = compact
            )

            Spacer(modifier = Modifier.height(if (compact) 12.dp else 14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
            ) {
                items(filteredCurrencies, key = { it.code }) { currency ->
                    CurrencyPickerRow(
                        currency = currency,
                        isSelected = currency.code == selectedCode,
                        compact = compact,
                        onClick = {
                            onSelect(currency)
                            onDismiss()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CurrencyPickerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) 46.dp else 50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(FxInputBg)
            .padding(horizontal = if (compact) 14.dp else 16.dp),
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
                    text = "Search by name, code or country...",
                    fontSize = if (compact) 13.sp else 14.sp,
                    color = FxTextMuted,
                    fontFamily = bodyFont,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = if (compact) 13.sp else 14.sp,
                    color = FxNavy,
                    fontFamily = bodyFont
                ),
                singleLine = true,
                cursorBrush = SolidColor(FxGold)
            )
        }
    }
}

@Composable
private fun CurrencyPickerRow(
    currency: CurrencyInfo,
    isSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(if (compact) 12.dp else 14.dp)
    val rowModifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .then(
            if (isSelected) {
                Modifier
                    .background(FxSelectedBg)
                    .border(1.dp, FxGold.copy(alpha = 0.55f), shape)
            } else {
                Modifier.background(FxSurface)
            }
        )
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
        .padding(
            horizontal = if (compact) 12.dp else 14.dp,
            vertical = if (compact) 12.dp else 14.dp
        )

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = currency.countryCode,
            modifier = Modifier.width(if (compact) 28.dp else 32.dp),
            fontSize = if (compact) 13.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = FxNavy,
            fontFamily = bodyFont,
            maxLines = 1
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = currency.code,
                fontSize = if (compact) 15.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                color = FxNavy,
                fontFamily = bodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = currency.subtitle,
                fontSize = if (compact) 11.sp else 12.sp,
                color = FxTextSecondary,
                fontFamily = bodyFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = FxGold,
                modifier = Modifier.size(if (compact) 18.dp else 20.dp)
            )
        }
    }
}
