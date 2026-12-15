package com.monolith.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.Haptics
import kotlinx.coroutines.delay

/**
 * Core neo-brutalist container: sharp 90° rectangle, thick solid ink border,
 * hard offset shadow, and optional mechanical press-into-shadow + release inversion.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BrutalistBox(
    modifier: Modifier = Modifier,
    borderWidth: Dp = MonolithDimens.BorderThick,
    shadowOffset: Dp = MonolithDimens.ShadowOffset,
    backgroundColor: Color = MonolithTheme.colors.surface,
    borderColor: Color = MonolithTheme.colors.ink,
    shadowColor: Color = MonolithTheme.colors.shadow,
    inverted: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.(isInvertedVisual: Boolean) -> Unit
) {
    val colors = MonolithTheme.colors
    val motion = MonolithTheme.motion
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current
    val density = LocalDensity.current

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var flashInverted by remember { mutableStateOf(false) }

    LaunchedEffect(flashInverted) {
        if (flashInverted) {
            delay(motion.microMs.coerceAtLeast(80).toLong())
            flashInverted = false
        }
    }

    val shadowPx = with(density) { shadowOffset.toPx() }
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && (onClick != null || onLongClick != null)) 1f else 0f,
        animationSpec = motion.microTween(),
        label = "box_press"
    )

    val effectiveInverted = inverted || flashInverted
    val targetBg = if (effectiveInverted) colors.ink else backgroundColor
    val animatedBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = motion.microTween(),
        label = "box_bg"
    )

    val clickableModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                Haptics.press(view, hapticsEnabled)
                if (motion.isEnabled) flashInverted = true
                onClick?.invoke()
            },
            onLongClick = onLongClick?.let { longAction ->
                {
                    Haptics.longPress(view, hapticsEnabled)
                    longAction()
                }
            }
        )
    } else {
        Modifier
    }

    // Reserve outer right/bottom space so hard shadow never clips or overlaps siblings
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                if (shadowPx > 0f) {
                    drawRect(
                        color = shadowColor,
                        topLeft = Offset(shadowPx, shadowPx),
                        size = size
                    )
                }
            }
            .graphicsLayer {
                translationX = shadowPx * pressProgress
                translationY = shadowPx * pressProgress
            }
            .background(animatedBg, RectangleShape)
            .border(borderWidth, borderColor, RectangleShape)
            .then(clickableModifier)
    ) {
        content(effectiveInverted)
    }
}
