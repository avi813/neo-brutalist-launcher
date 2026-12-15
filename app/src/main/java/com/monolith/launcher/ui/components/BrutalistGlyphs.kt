package com.monolith.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.monolith.launcher.data.model.WeatherCondition
import com.monolith.launcher.ui.theme.MonolithTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Minimal geometric glyphs drawn with 2-3dp strokes. No icon libraries, no rounded caps.
 */
@Composable
fun BrutalistCloseGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 18.dp,
    strokeWidth: Dp = 2.5.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Close" }
    ) {
        val stroke = strokeWidth.toPx()
        val pad = stroke * 0.8f
        drawLine(color, Offset(pad, pad), Offset(this.size.width - pad, this.size.height - pad), stroke, StrokeCap.Square)
        drawLine(color, Offset(this.size.width - pad, pad), Offset(pad, this.size.height - pad), stroke, StrokeCap.Square)
    }
}

@Composable
fun BrutalistArrowGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 18.dp,
    strokeWidth: Dp = 2.5.dp,
    pointLeft: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val w = this.size.width
        val h = this.size.height
        val cy = h / 2f
        val pad = stroke
        if (pointLeft) {
            drawLine(color, Offset(w - pad, cy), Offset(pad, cy), stroke, StrokeCap.Square)
            drawLine(color, Offset(pad, cy), Offset(w * 0.45f, pad), stroke, StrokeCap.Square)
            drawLine(color, Offset(pad, cy), Offset(w * 0.45f, h - pad), stroke, StrokeCap.Square)
        } else {
            drawLine(color, Offset(pad, cy), Offset(w - pad, cy), stroke, StrokeCap.Square)
            drawLine(color, Offset(w - pad, cy), Offset(w * 0.55f, pad), stroke, StrokeCap.Square)
            drawLine(color, Offset(w - pad, cy), Offset(w * 0.55f, h - pad), stroke, StrokeCap.Square)
        }
    }
}

@Composable
fun BrutalistChevronGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 14.dp,
    strokeWidth: Dp = 2.5.dp,
    pointUp: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val w = this.size.width
        val h = this.size.height
        val pad = stroke
        val path = Path().apply {
            if (pointUp) {
                moveTo(pad, h * 0.68f)
                lineTo(w / 2f, h * 0.28f)
                lineTo(w - pad, h * 0.68f)
            } else {
                moveTo(pad, h * 0.32f)
                lineTo(w / 2f, h * 0.72f)
                lineTo(w - pad, h * 0.32f)
            }
        }
        drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }
}

@Composable
fun BrutalistPlusGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 16.dp,
    strokeWidth: Dp = 2.5.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val w = this.size.width
        val h = this.size.height
        val pad = stroke * 0.5f
        drawLine(color, Offset(pad, h / 2f), Offset(w - pad, h / 2f), stroke, StrokeCap.Square)
        drawLine(color, Offset(w / 2f, pad), Offset(w / 2f, h - pad), stroke, StrokeCap.Square)
    }
}

@Composable
fun BrutalistSlidersGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 18.dp,
    strokeWidth: Dp = 2.2.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Settings" }
    ) {
        val stroke = strokeWidth.toPx()
        val w = this.size.width
        val h = this.size.height
        val y1 = h * 0.25f
        val y2 = h * 0.75f
        drawLine(color, Offset(0f, y1), Offset(w, y1), stroke, StrokeCap.Square)
        drawRect(color, topLeft = Offset(w * 0.22f, y1 - stroke * 1.4f), size = Size(stroke * 2.2f, stroke * 2.8f))
        drawLine(color, Offset(0f, y2), Offset(w, y2), stroke, StrokeCap.Square)
        drawRect(color, topLeft = Offset(w * 0.60f, y2 - stroke * 1.4f), size = Size(stroke * 2.2f, stroke * 2.8f))
    }
}

@Composable
fun BrutalistBoltGlyph(
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.accent,
    size: Dp = 14.dp
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Charging" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.58f, 0f)
            lineTo(w * 0.14f, h * 0.54f)
            lineTo(w * 0.48f, h * 0.54f)
            lineTo(w * 0.40f, h)
            lineTo(w * 0.86f, h * 0.44f)
            lineTo(w * 0.52f, h * 0.44f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun BrutalistWeatherGlyph(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    color: Color = MonolithTheme.colors.ink,
    size: Dp = 32.dp,
    animate: Boolean = true
) {
    val motion = MonolithTheme.motion
    val shouldAnimate = animate && motion.isFull

    val phase = if (shouldAnimate) {
        val infinite = rememberInfiniteTransition(label = "weather_glyph")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "weather_phase"
        )
        value
    } else {
        0f
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = condition.label }
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 2.4.dp.toPx()
        val style = Stroke(width = stroke, cap = StrokeCap.Square, join = StrokeJoin.Miter)

        when (condition) {
            WeatherCondition.CLEAR -> {
                val cx = w / 2f
                val cy = h / 2f
                val innerR = w * 0.18f
                val rayStart = w * 0.30f
                val rayEnd = w * 0.44f
                rotate(degrees = phase * 45f, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(cx - innerR, cy - innerR),
                        size = Size(innerR * 2f, innerR * 2f),
                        style = style
                    )
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * PI / 180.0
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        drawLine(
                            color = color,
                            start = Offset(cx + cosA * rayStart, cy + sinA * rayStart),
                            end = Offset(cx + cosA * rayEnd, cy + sinA * rayEnd),
                            strokeWidth = stroke,
                            cap = StrokeCap.Square
                        )
                    }
                }
            }

            WeatherCondition.PARTLY_CLOUDY -> {
                val shift = if (shouldAnimate) sin(phase * 2f * PI.toFloat()) * 1.5.dp.toPx() else 0f
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.54f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.28f),
                    style = style
                )
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.12f + shift, h * 0.46f),
                    size = Size(w * 0.68f, h * 0.34f),
                    style = style
                )
            }

            WeatherCondition.CLOUDY -> {
                val shift = if (shouldAnimate) sin(phase * 2f * PI.toFloat()) * 1.8.dp.toPx() else 0f
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.24f - shift * 0.5f, h * 0.22f),
                    size = Size(w * 0.52f, h * 0.24f),
                    style = style
                )
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.10f + shift, h * 0.46f),
                    size = Size(w * 0.80f, h * 0.32f),
                    style = style
                )
            }

            WeatherCondition.FOG -> {
                val shift = if (shouldAnimate) sin(phase * 2f * PI.toFloat()) * 2.dp.toPx() else 0f
                drawLine(color, Offset(w * 0.10f + shift, h * 0.28f), Offset(w * 0.90f + shift, h * 0.28f), stroke, StrokeCap.Square)
                drawLine(color, Offset(w * 0.18f - shift, h * 0.52f), Offset(w * 0.82f - shift, h * 0.52f), stroke, StrokeCap.Square)
                drawLine(color, Offset(w * 0.10f + shift, h * 0.76f), Offset(w * 0.90f + shift, h * 0.76f), stroke, StrokeCap.Square)
            }

            WeatherCondition.DRIZZLE, WeatherCondition.RAIN -> {
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = Size(w * 0.76f, h * 0.34f),
                    style = style
                )
                val dropOffset = if (shouldAnimate) (phase * h * 0.18f) % (h * 0.18f) else 0f
                val xs = if (condition == WeatherCondition.RAIN) listOf(0.24f, 0.50f, 0.76f) else listOf(0.34f, 0.66f)
                for (rx in xs) {
                    val x = w * rx
                    val yStart = h * 0.60f + dropOffset * 0.6f
                    drawLine(
                        color = color,
                        start = Offset(x, yStart),
                        end = Offset(x - w * 0.06f, (yStart + h * 0.20f).coerceAtMost(h * 0.94f)),
                        strokeWidth = stroke,
                        cap = StrokeCap.Square
                    )
                }
            }

            WeatherCondition.SNOW -> {
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = Size(w * 0.76f, h * 0.34f),
                    style = style
                )
                val dropOffset = if (shouldAnimate) (phase * h * 0.12f) % (h * 0.12f) else 0f
                val sq = 4.dp.toPx()
                for (rx in listOf(0.24f, 0.50f, 0.76f)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(w * rx - sq / 2f, h * 0.64f + dropOffset),
                        size = Size(sq, sq)
                    )
                }
            }

            WeatherCondition.STORM -> {
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.12f, h * 0.14f),
                    size = Size(w * 0.76f, h * 0.32f),
                    style = style
                )
                val path = Path().apply {
                    moveTo(w * 0.56f, h * 0.48f)
                    lineTo(w * 0.38f, h * 0.72f)
                    lineTo(w * 0.54f, h * 0.72f)
                    lineTo(w * 0.44f, h * 0.94f)
                }
                drawPath(path, color, style = style)
            }

            WeatherCondition.UNKNOWN -> {
                drawRect(
                    color = color,
                    topLeft = Offset(w * 0.20f, h * 0.20f),
                    size = Size(w * 0.60f, h * 0.60f),
                    style = style
                )
                drawLine(color, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.80f, h * 0.80f), stroke, StrokeCap.Square)
            }
        }
    }
}
