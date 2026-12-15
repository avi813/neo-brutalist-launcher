package com.monolith.launcher.ui.widgets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolith.launcher.data.model.DateFormatOption
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistDivider
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Giant display clock module with individually rolling mechanical digits,
 * 12h/24h support, optional seconds, and formatted mono date line.
 */
@Composable
fun ClockWidget(
    is24Hour: Boolean,
    showSeconds: Boolean,
    dateFormat: DateFormatOption,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(showSeconds) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            val stepMs = if (showSeconds) 1000L else 60_000L
            val delayMs = stepMs - (current % stepMs) + 16L
            delay(delayMs)
        }
    }

    val calendar = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }

    val hourValue = if (is24Hour) {
        calendar.get(Calendar.HOUR_OF_DAY)
    } else {
        val h = calendar.get(Calendar.HOUR)
        if (h == 0) 12 else h
    }
    val minuteValue = calendar.get(Calendar.MINUTE)
    val secondValue = calendar.get(Calendar.SECOND)
    val amPm = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

    val hourStr = String.format(Locale.US, "%02d", hourValue)
    val minuteStr = String.format(Locale.US, "%02d", minuteValue)
    val secondStr = String.format(Locale.US, "%02d", secondValue)

    val dateFormatter = remember(dateFormat) {
        SimpleDateFormat(dateFormat.pattern, Locale.US)
    }
    val formattedDate = remember(nowMillis / 60_000L, dateFormat) {
        dateFormatter.format(Date(nowMillis)).uppercase(Locale.US)
    }

    val timeStyle = if (showSeconds) {
        typography.clockHuge.copy(fontSize = 68.sp, lineHeight = 70.sp)
    } else {
        typography.clockHuge
    }

    BrutalistBox(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "$hourStr:$minuteStr ${if (!is24Hour) amPm else ""} $formattedDate"
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MonolithDimens.Grid2)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = "TIME",
                    style = typography.monoLabel.copy(color = colors.mutedText)
                )
                if (!is24Hour) {
                    BasicText(
                        text = amPm,
                        style = typography.monoLabel.copy(color = colors.ink)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                RollingDigit(digit = hourStr[0], style = timeStyle)
                RollingDigit(digit = hourStr[1], style = timeStyle)
                BasicText(
                    text = ":",
                    style = timeStyle.copy(color = colors.ink),
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                RollingDigit(digit = minuteStr[0], style = timeStyle)
                RollingDigit(digit = minuteStr[1], style = timeStyle)

                if (showSeconds) {
                    Spacer(modifier = Modifier.width(6.dp))
                    val secStyle = typography.displayMedium.copy(color = colors.mutedText)
                    Row(modifier = Modifier.padding(bottom = 8.dp)) {
                        RollingDigit(digit = secondStr[0], style = secStyle)
                        RollingDigit(digit = secondStr[1], style = secStyle)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            BrutalistDivider(thickness = MonolithDimens.BorderMedium)
            Spacer(modifier = Modifier.height(8.dp))

            BasicText(
                text = formattedDate,
                style = typography.monoBodyBold.copy(color = colors.ink, letterSpacing = 2.sp)
            )
        }
    }
}

@Composable
private fun RollingDigit(
    digit: Char,
    style: TextStyle
) {
    val colors = MonolithTheme.colors
    val motion = MonolithTheme.motion

    AnimatedContent(
        targetState = digit,
        transitionSpec = {
            if (!motion.isEnabled) {
                ContentTransform(
                    targetContentEnter = slideInVertically(snap()) { 0 },
                    initialContentExit = slideOutVertically(snap()) { 0 }
                )
            } else {
                val spec = tween<androidx.compose.ui.unit.IntOffset>(
                    durationMillis = motion.digitRollMs,
                    easing = MonolithMotion.CrispEaseOut
                )
                slideInVertically(animationSpec = spec) { fullHeight -> fullHeight } togetherWith
                    slideOutVertically(animationSpec = spec) { fullHeight -> -fullHeight }
            }
        },
        modifier = Modifier.clipToBounds(),
        label = "clock_digit_roll"
    ) { char ->
        BasicText(
            text = char.toString(),
            style = style.copy(color = if (style.color != androidx.compose.ui.graphics.Color.Unspecified) style.color else colors.ink),
            maxLines = 1
        )
    }
}
