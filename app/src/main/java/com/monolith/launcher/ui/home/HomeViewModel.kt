package com.monolith.launcher.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monolith.launcher.MonolithApplication
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.BatteryState
import com.monolith.launcher.data.model.CalendarUiState
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.WeatherUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MonolithApplication
    private val settingsRepo = app.settingsRepository
    private val appRepo = app.appRepository
    private val batteryRepo = app.batteryRepository
    private val calendarRepo = app.calendarRepository
    private val weatherRepo = app.weatherRepository

    val settings: StateFlow<LauncherSettings> = settingsRepo.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherSettings()
    )

    val batteryState: StateFlow<BatteryState> = batteryRepo.batteryState

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _calendarState = MutableStateFlow(CalendarUiState())
    val calendarState: StateFlow<CalendarUiState> = _calendarState.asStateFlow()

    /**
     * Resolves the 4-5 dock apps in user-configured order.
     * Falls back to 4 sensible installed apps on first launch until user customizes the dock.
     */
    val dockApps: StateFlow<List<AppInfo>> = combine(
        appRepo.apps,
        settings.map { it.dockAppIds }.distinctUntilChanged()
    ) { installedApps, configuredIds ->
        if (installedApps.isEmpty()) return@combine emptyList()
        if (configuredIds.isNotEmpty()) {
            val byId = installedApps.associateBy { it.id }
            configuredIds.mapNotNull { byId[it] }.take(5)
        } else {
            pickDefaultDockApps(installedApps)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        observeWeatherTrigger()
        observeCalendarTrigger()
        startPeriodicWeatherRefresh()
    }

    private fun observeWeatherTrigger() {
        viewModelScope.launch {
            settings
                .map {
                    Triple(
                        it.weatherUnit,
                        it.weatherLocationMode,
                        it.manualCity to it.weatherRefreshMinutes
                    )
                }
                .distinctUntilChanged()
                .collect {
                    refreshWeather(forceRefresh = false)
                }
        }
    }

    private fun observeCalendarTrigger() {
        viewModelScope.launch {
            settings
                .map { it.selectedCalendarIds }
                .distinctUntilChanged()
                .collect {
                    refreshCalendar()
                }
        }
    }

    private fun startPeriodicWeatherRefresh() {
        viewModelScope.launch {
            while (true) {
                val intervalMs = settings.value.weatherRefreshMinutes.coerceAtLeast(15) * 60_000L
                delay(intervalMs)
                refreshWeather(forceRefresh = false)
            }
        }
    }

    fun refreshWeather(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            val current = _weatherState.value
            if (current is WeatherUiState.Success) {
                _weatherState.value = current.copy(isRefreshing = true)
            } else if (forceRefresh) {
                _weatherState.value = WeatherUiState.Loading
            }
            _weatherState.value = weatherRepo.fetchWeather(
                settings = settings.value,
                forceRefresh = forceRefresh
            )
        }
    }

    fun refreshCalendar() {
        viewModelScope.launch {
            _calendarState.value = calendarRepo.loadUpcomingEvents(settings.value.selectedCalendarIds)
        }
    }

    fun onResumeRefresh() {
        refreshCalendar()
        refreshWeather(forceRefresh = false)
    }

    private fun pickDefaultDockApps(installed: List<AppInfo>): List<AppInfo> {
        val keywords = listOf("phone", "dialer", "message", "sms", "chrome", "browser", "camera")
        val picked = LinkedHashMap<String, AppInfo>()
        for (kw in keywords) {
            if (picked.size >= 4) break
            val match = installed.firstOrNull {
                it.id !in picked &&
                    (it.label.contains(kw, ignoreCase = true) ||
                        it.packageName.contains(kw, ignoreCase = true))
            }
            if (match != null) picked[match.id] = match
        }
        for (appInfo in installed) {
            if (picked.size >= 4) break
            if (appInfo.id !in picked) picked[appInfo.id] = appInfo
        }
        return picked.values.toList()
    }
}
