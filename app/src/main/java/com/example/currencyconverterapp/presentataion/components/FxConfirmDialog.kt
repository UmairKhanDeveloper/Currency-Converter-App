package com.example.currencyconverterapp.presentataion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.example.currencyconverterapp.ui.theme.FxCardBorder
import com.example.currencyconverterapp.ui.theme.FxError
import com.example.currencyconverterapp.ui.theme.FxErrorBg
import com.example.currencyconverterapp.ui.theme.FxInputBg
import com.example.currencyconverterapp.ui.theme.FxNavy
import com.example.currencyconverterapp.ui.theme.FxSurface
import com.example.currencyconverterapp.ui.theme.FxTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val bodyFont = FontFamily.SansSerif

@Composable
fun FxConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var isPresented by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val scrimAlpha = remember { Animatable(0f) }
    val cardAlpha = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.9f) }
    val cardOffsetY = remember { Animatable(28f) }

    LaunchedEffect(Unit) {
        launch {
            scrimAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            cardAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            cardScale.animateTo(
                1f,
                spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            cardOffsetY.animateTo(
                0f,
                spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    fun animateOut(action: () -> Unit) {
        scope.launch {
            launch {
                scrimAlpha.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
            }
            launch {
                cardAlpha.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
            }
            launch {
                cardScale.animateTo(0.94f, tween(200, easing = FastOutSlowInEasing))
            }
            launch {
                cardOffsetY.animateTo(16f, tween(200, easing = FastOutSlowInEasing))
            }
            delay(200)
            isPresented = false
            action()
        }
    }

    if (!isPresented) return

    Dialog(
        onDismissRequest = { animateOut(onDismiss) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .graphicsLayer { alpha = scrimAlpha.value }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = cardAlpha.value
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        translationY = cardOffsetY.value
                    },
                shape = RoundedCornerShape(20.dp),
                color = FxSurface,
                shadowElevation = 12.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, FxCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(FxErrorBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = FxError,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = FxNavy,
                        fontFamily = bodyFont,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = message,
                        fontSize = 14.sp,
                        color = FxTextSecondary,
                        fontFamily = bodyFont,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FxDialogButton(
                            text = dismissText,
                            background = FxInputBg,
                            textColor = FxNavy,
                            modifier = Modifier.weight(1f),
                            onClick = { animateOut(onDismiss) }
                        )
                        FxDialogButton(
                            text = confirmText,
                            background = FxError,
                            textColor = Color.White,
                            modifier = Modifier.weight(1f),
                            onClick = { animateOut(onConfirm) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FxDialogButton(
    text: String,
    background: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(46.dp)
            .fxPressScale(interactionSource, pressedScale = 0.95f)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            fontFamily = bodyFont,
            letterSpacing = 0.3.sp
        )
    }
}
