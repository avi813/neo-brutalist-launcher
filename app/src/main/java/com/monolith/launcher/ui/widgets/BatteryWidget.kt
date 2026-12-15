package com.monolith.launcher.ui.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.monolith.launcher.data.model.BatteryState
import com.monolith.launcher.ui.components.BrutalistBoltGlyph
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme

/**
 * Battery module: large display percentage + 10 hard rectangular segments that animate sequentially.
 * Accent color appears ONLY on the charging indicator or when battery <= 15%.
 */
@Composable
fun BatteryWidget(
    state: BatteryState,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion

    val filledCount = state.filledSegments
    val useAccent = state.isCharging || state.isLow

    BrutalistBox(
        modifier = modifier.semantics {
            contentDescription = "Battery ${state.level} percent ${if (state.isCharging) "charging" else ""}"
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MonolithDimens.Grid2),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = when {
                        state.isCharging -> "CHG"
                        state.isLow -> "LOW"
                        else -> "PWR"
                    },
                    style = typography.monoLabel.copy(
                        color = if (useAccent) colors.accent else colors.mutedText
                    )
                )
                if (state.isCharging) {
                    BrutalistBoltGlyph(color = colors.accent, size = 14.dp)
                } else if (state.isLow) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(8.dp)
                            .background(colors.accent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            BasicText(
                text = "${state.level}%",
                style = typography.displayLarge.copy(color = colors.ink),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 10 hard rectangular segments filling/emptying sequentially
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (i in 0 until 10) {
                    val isFilled = i < filledCount
                    val fillScale by animateFloatAsState(
                        targetValue = if (isFilled) 1f else 0f,
                        animationSpec = if (!motion.isEnabled) {
                            snap()
                        } else {
                            tween(
                                durationMillis = motion.microMs,
                                delayMillis = i * motion.staggerMs,
                                easing = MonolithMotion.CrispEaseOut
                            )
                        },
                        label = "bat_seg_$i"
                    )
                    val segColor = if (state.isLow && i == 0) colors.accent else colors.ink

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(colors.surfaceAlt, RectangleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleY = fillScale
                                }
                                .background(segColor, RectangleShape)
                        )
                    }
                }
            }
        }
    }
}
