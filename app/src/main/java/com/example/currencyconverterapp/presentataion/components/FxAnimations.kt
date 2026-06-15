package com.example.currencyconverterapp.presentataion.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val STAGGER_STEP_MS = 55L
private const val MAX_STAGGER_DELAY_MS = 480L
private const val LIST_STAGGER_STEP_MS = 38L
private const val MAX_LIST_STAGGER_MS = 360L

@Composable
fun FxStaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(32f) }

    LaunchedEffect(Unit) {
        delay((index * STAGGER_STEP_MS).coerceAtMost(MAX_STAGGER_DELAY_MS))
        launch {
            alpha.animateTo(1f, tween(440, easing = FastOutSlowInEasing))
        }
        launch {
            offsetY.animateTo(
                0f,
                spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offsetY.value
        }
    ) {
        content()
    }
}

fun Modifier.fxLazyItemEntrance(index: Int): Modifier = composed {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(22f) }

    LaunchedEffect(Unit) {
        delay((index * LIST_STAGGER_STEP_MS).coerceAtMost(MAX_LIST_STAGGER_MS))
        launch {
            alpha.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
        launch {
            offsetY.animateTo(
                0f,
                spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    graphicsLayer {
        this.alpha = alpha.value
        translationY = offsetY.value
    }
}

fun Modifier.fxPressScale(
    interactionSource: MutableInteractionSource? = null,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "fxPressScale"
    )
    scale(scale)
}

@Composable
fun rememberFxRefreshRotation(isRefreshing: Boolean): Float {
    val rotation by animateFloatAsState(
        targetValue = if (isRefreshing) 360f else 0f,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "fxRefreshRotation"
    )
    return rotation
}

@Composable
fun FxAnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(380, easing = FastOutSlowInEasing)) +
            slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = tween(420, easing = FastOutSlowInEasing)
            ),
        exit = fadeOut(tween(220))
    ) {
        content()
    }
}
