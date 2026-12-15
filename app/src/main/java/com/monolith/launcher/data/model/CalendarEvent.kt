package com.monolith.launcher.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class CalendarAccount(
    val id: Long,
    val displayName: String,
    val accountName: String
)

@Immutable
data class CalendarEvent(
    val id: Long,
    val title: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val isAllDay: Boolean,
    val calendarId: Long
)

@Immutable
data class CalendarUiState(
    val hasPermission: Boolean = false,
    val events: List<CalendarEvent> = emptyList(),
    val eventDaysOfMonth: Set<Int> = emptySet()
)
