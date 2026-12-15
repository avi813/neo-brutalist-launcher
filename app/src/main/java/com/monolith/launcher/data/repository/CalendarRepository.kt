package com.monolith.launcher.data.repository

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.monolith.launcher.data.model.CalendarAccount
import com.monolith.launcher.data.model.CalendarEvent
import com.monolith.launcher.data.model.CalendarUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Reads device calendars and upcoming event instances through CalendarContract.
 */
class CalendarRepository(private val context: Context) {

    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun getAvailableCalendars(): List<CalendarAccount> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) return@withContext emptyList()
        val results = mutableListOf<CalendarAccount>()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME
        )
        val selection = "${CalendarContract.Calendars.VISIBLE} = 1"
        try {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                selection,
                null,
                "${CalendarContract.Calendars.CALENDAR_DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
                val accIdx = cursor.getColumnIndexOrThrow(CalendarContract.Calendars.ACCOUNT_NAME)
                while (cursor.moveToNext()) {
                    results.add(
                        CalendarAccount(
                            id = cursor.getLong(idIdx),
                            displayName = cursor.getString(nameIdx)?.trim().orEmpty().ifEmpty { "CALENDAR" },
                            accountName = cursor.getString(accIdx)?.trim().orEmpty()
                        )
                    )
                }
            }
        } catch (_: Exception) {
            return@withContext emptyList()
        }
        results
    }

    suspend fun loadUpcomingEvents(selectedCalendarIds: Set<Long>): CalendarUiState =
        withContext(Dispatchers.IO) {
            if (!hasCalendarPermission()) {
                return@withContext CalendarUiState(hasPermission = false)
            }

            val now = System.currentTimeMillis()
            val windowEnd = now + 7L * 24L * 60L * 60L * 1000L

            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, now)
            ContentUris.appendId(builder, windowEnd)

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.CALENDAR_ID
            )

            val events = mutableListOf<CalendarEvent>()
            val eventDays = mutableSetOf<Int>()
            val cal = Calendar.getInstance()

            try {
                context.contentResolver.query(
                    builder.build(),
                    projection,
                    null,
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC"
                )?.use { cursor ->
                    val eventIdIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
                    val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                    val beginIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                    val endIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                    val allDayIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                    val calIdIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.CALENDAR_ID)

                    while (cursor.moveToNext()) {
                        val calId = cursor.getLong(calIdIdx)
                        if (selectedCalendarIds.isNotEmpty() && calId !in selectedCalendarIds) {
                            continue
                        }
                        val begin = cursor.getLong(beginIdx)
                        val end = cursor.getLong(endIdx)
                        if (end < now) continue

                        val title = cursor.getString(titleIdx)?.trim().orEmpty().ifEmpty { "UNTITLED" }
                        val isAllDay = cursor.getInt(allDayIdx) == 1

                        cal.timeInMillis = begin
                        eventDays.add(cal.get(Calendar.DAY_OF_MONTH))

                        if (events.size < 3) {
                            events.add(
                                CalendarEvent(
                                    id = cursor.getLong(eventIdIdx),
                                    title = title,
                                    startTimeMillis = begin,
                                    endTimeMillis = end,
                                    isAllDay = isAllDay,
                                    calendarId = calId
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                return@withContext CalendarUiState(hasPermission = true)
            }

            CalendarUiState(
                hasPermission = true,
                events = events,
                eventDaysOfMonth = eventDays
            )
        }
}
