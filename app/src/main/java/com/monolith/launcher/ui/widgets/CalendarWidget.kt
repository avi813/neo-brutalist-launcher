package com.monolith.launcher.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monolith.launcher.data.model.CalendarEvent
import com.monolith.launcher.data.model.CalendarUiState
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistDivider
import com.monolith.launcher.ui.components.PermissionGate
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.Haptics
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Calendar module: today's date block + compact 7-day week strip (today inverted)
 * + next 2-3 upcoming events (time + title only). Tapping an event opens it.
 */
@Composable
fun CalendarWidget(
    state: CalendarUiState,
    is24Hour: Boolean,
    onEventClick: (CalendarEvent) -> Unit,
    onRequestCalendarPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current

    val weekDays = remember { buildCurrentWeekStrip() }
    val todayDayOfMonth = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH) }
    val todayMonthLabel = remember {
        SimpleDateFormat("MMM", Locale.US).format(Date()).uppercase(Locale.US)
    }

    val timeFormatter = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", Locale.US)
    }

    BrutalistBox(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Calendar" }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MonolithDimens.Grid2)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today's inverted date block
                Column(
                    modifier = Modifier
                        .background(colors.ink, RectangleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BasicText(
                        text = todayMonthLabel,
                        style = typography.monoCaption.copy(color = colors.onInk)
                    )
                    BasicText(
                        text = String.format(Locale.US, "%02d", todayDayOfMonth),
                        style = typography.displayMedium.copy(color = colors.onInk)
                    )
                }

                // Compact 7-day week strip
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                ) {
                    weekDays.forEachIndexed { index, day ->
                        val isToday = day.dayOfMonth == todayDayOfMonth
                        val hasEvent = day.dayOfMonth in state.eventDaysOfMonth
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isToday) colors.ink else colors.surface)
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BasicText(
                                text = day.shortLabel,
                                style = typography.monoCaption.copy(
                                    color = if (isToday) colors.onInk else colors.mutedText
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            BasicText(
                                text = day.dayOfMonth.toString(),
                                style = typography.monoBodyBold.copy(
                                    color = if (isToday) colors.onInk else colors.ink
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        when {
                                            hasEvent && isToday -> colors.onInk
                                            hasEvent -> colors.ink
                                            else -> androidx.compose.ui.graphics.Color.Transparent
                                        }
                                    )
                            )
                        }
                        if (index < weekDays.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(colors.ink.copy(alpha = 0.25f))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            BrutalistDivider(thickness = MonolithDimens.BorderMedium)
            Spacer(modifier = Modifier.height(10.dp))

            if (!state.hasPermission) {
                PermissionGate(
                    permissionLabel = "NO CALENDAR ACCESS",
                    onRequestPermission = onRequestCalendarPermission
                )
            } else if (state.events.isEmpty()) {
                BasicText(
                    text = "NO EVENTS",
                    style = typography.monoLabel.copy(color = colors.mutedText)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.events.take(3).forEachIndexed { idx, event ->
                        val timeText = if (event.isAllDay) {
                            "ALL DAY"
                        } else {
                            timeFormatter.format(Date(event.startTimeMillis)).uppercase(Locale.US)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    Haptics.press(view, hapticsEnabled)
                                    onEventClick(event)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BasicText(
                                text = timeText,
                                style = typography.monoCaption.copy(color = colors.mutedText),
                                modifier = Modifier.width(64.dp),
                                maxLines = 1
                            )
                            BasicText(
                                text = event.title.uppercase(Locale.US),
                                style = typography.monoBodyBold.copy(color = colors.ink),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (idx < state.events.take(3).lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(colors.ink.copy(alpha = 0.25f))
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class WeekDayCell(
    val shortLabel: String,
    val dayOfMonth: Int
)

private fun buildCurrentWeekStrip(): List<WeekDayCell> {
    val cal = Calendar.getInstance()
    cal.firstDayOfWeek = Calendar.MONDAY
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val diffFromMonday = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
    cal.add(Calendar.DAY_OF_MONTH, diffFromMonday)

    val labels = listOf("M", "T", "W", "T", "F", "S", "S")
    return List(7) { index ->
        val cell = WeekDayCell(
            shortLabel = labels[index],
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
        cal.add(Calendar.DAY_OF_MONTH, 1)
        cell
    }
}
