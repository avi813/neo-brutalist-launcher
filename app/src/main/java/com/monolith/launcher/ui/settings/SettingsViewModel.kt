package com.monolith.launcher.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monolith.launcher.MonolithApplication
import com.monolith.launcher.data.model.AccentPreset
import com.monolith.launcher.data.model.AnimationLevel
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.CalendarAccount
import com.monolith.launcher.data.model.DateFormatOption
import com.monolith.launcher.data.model.DrawerSortOrder
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.ThemeMode
import com.monolith.launcher.data.model.WeatherLocationMode
import com.monolith.launcher.data.model.WeatherUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MonolithApplication
    private val settingsRepo = app.settingsRepository
    private val appRepo = app.appRepository
    private val calendarRepo = app.calendarRepository

    val settings: StateFlow<LauncherSettings> = settingsRepo.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherSettings()
    )

    val allApps: StateFlow<List<AppInfo>> = appRepo.apps

    private val _availableCalendars = MutableStateFlow<List<CalendarAccount>>(emptyList())
    val availableCalendars: StateFlow<List<CalendarAccount>> = _availableCalendars.asStateFlow()

    private val _hasCalendarPermission = MutableStateFlow(calendarRepo.hasCalendarPermission())
    val hasCalendarPermission: StateFlow<Boolean> = _hasCalendarPermission.asStateFlow()

    init {
        refreshCalendars()
    }

    fun refreshCalendars() {
        _hasCalendarPermission.value = calendarRepo.hasCalendarPermission()
        viewModelScope.launch {
            _availableCalendars.value = calendarRepo.getAvailableCalendars()
        }
    }

    fun setThemeMode(mode: ThemeMode) = launch { settingsRepo.setThemeMode(mode) }
    fun setAccentPreset(preset: AccentPreset) = launch { settingsRepo.setAccentPreset(preset) }
    fun set24HourClock(enabled: Boolean) = launch { settingsRepo.set24HourClock(enabled) }
    fun setShowSeconds(enabled: Boolean) = launch { settingsRepo.setShowSeconds(enabled) }
    fun setDateFormat(format: DateFormatOption) = launch { settingsRepo.setDateFormat(format) }
    fun setWeatherUnit(unit: WeatherUnit) = launch { settingsRepo.setWeatherUnit(unit) }
    fun setWeatherLocationMode(mode: WeatherLocationMode) = launch { settingsRepo.setWeatherLocationMode(mode) }
    fun setManualCity(city: String) = launch { settingsRepo.setManualCity(city) }
    fun setWeatherRefreshMinutes(minutes: Int) = launch { settingsRepo.setWeatherRefreshMinutes(minutes) }
    fun setDrawerSortOrder(order: DrawerSortOrder) = launch { settingsRepo.setDrawerSortOrder(order) }
    fun setShowAzRail(enabled: Boolean) = launch { settingsRepo.setShowAzRail(enabled) }
    fun setSearchAutoLaunch(enabled: Boolean) = launch { settingsRepo.setSearchAutoLaunch(enabled) }
    fun setAnimationLevel(level: AnimationLevel) = launch { settingsRepo.setAnimationLevel(level) }
    fun setHapticsEnabled(enabled: Boolean) = launch { settingsRepo.setHapticsEnabled(enabled) }
    fun unhideApp(appId: String) = launch { settingsRepo.unhideApp(appId) }
    fun resetToDefaults() = launch { settingsRepo.resetToDefaults() }

    fun toggleCalendarSelection(calendarId: Long) = launch {
        val current = settings.value.selectedCalendarIds
        val allIds = _availableCalendars.value.map { it.id }.toSet()
        // Empty set means "all calendars selected"
        val effective = if (current.isEmpty()) allIds else current
        val updated = if (calendarId in effective) effective - calendarId else effective + calendarId
        // If all are selected again, store empty set to represent all
        settingsRepo.setSelectedCalendarIds(if (updated.size == allIds.size) emptySet() else updated)
    }

    fun toggleDockApp(appId: String) = launch {
        val current = settings.value.dockAppIds.toMutableList()
        if (appId in current) {
            current.remove(appId)
        } else if (current.size < 5) {
            current.add(appId)
        }
        settingsRepo.setDockAppIds(current)
    }

    fun moveDockApp(fromIndex: Int, toIndex: Int) = launch {
        val current = settings.value.dockAppIds.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices) return@launch
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        settingsRepo.setDockAppIds(current)
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
