package com.monolith.launcher.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.monolith.launcher.data.model.AccentPreset
import com.monolith.launcher.data.model.AnimationLevel
import com.monolith.launcher.data.model.DateFormatOption
import com.monolith.launcher.data.model.DrawerSortOrder
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.ThemeMode
import com.monolith.launcher.data.model.WeatherCondition
import com.monolith.launcher.data.model.WeatherData
import com.monolith.launcher.data.model.WeatherLocationMode
import com.monolith.launcher.data.model.WeatherUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "monolith_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val DATE_FORMAT = stringPreferencesKey("date_format")
        val WEATHER_UNIT = stringPreferencesKey("weather_unit")
        val WEATHER_LOCATION_MODE = stringPreferencesKey("weather_location_mode")
        val MANUAL_CITY = stringPreferencesKey("manual_city")
        val WEATHER_REFRESH_MIN = intPreferencesKey("weather_refresh_min")
        val SELECTED_CALENDAR_IDS = stringSetPreferencesKey("selected_calendar_ids")
        val DOCK_APP_IDS_ORDERED = stringPreferencesKey("dock_app_ids_ordered")
        val DRAWER_SORT_ORDER = stringPreferencesKey("drawer_sort_order")
        val SHOW_AZ_RAIL = booleanPreferencesKey("show_az_rail")
        val SEARCH_AUTO_LAUNCH = booleanPreferencesKey("search_auto_launch")
        val HIDDEN_APP_IDS = stringSetPreferencesKey("hidden_app_ids")
        val ANIMATION_LEVEL = stringPreferencesKey("animation_level")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")

        // Cached weather
        val CACHE_TEMP = intPreferencesKey("cache_weather_temp")
        val CACHE_IS_CELSIUS = booleanPreferencesKey("cache_weather_celsius")
        val CACHE_CONDITION = stringPreferencesKey("cache_weather_condition")
        val CACHE_LOCATION = stringPreferencesKey("cache_weather_location")
        val CACHE_IS_DAY = booleanPreferencesKey("cache_weather_is_day")
        val CACHE_UPDATED_AT = longPreferencesKey("cache_weather_updated_at")
    }

    val settings: Flow<LauncherSettings> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val dockRaw = prefs[Keys.DOCK_APP_IDS_ORDERED].orEmpty()
            val dockList = if (dockRaw.isBlank()) {
                emptyList()
            } else {
                dockRaw.split("|").filter { it.isNotBlank() }
            }
            val calIds = prefs[Keys.SELECTED_CALENDAR_IDS]
                ?.mapNotNull { it.toLongOrNull() }
                ?.toSet()
                ?: emptySet()

            LauncherSettings(
                themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.LIGHT),
                accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.SIGNAL),
                is24HourClock = prefs[Keys.IS_24_HOUR] ?: true,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
                dateFormat = enumOrDefault(prefs[Keys.DATE_FORMAT], DateFormatOption.EEE_DD_MMM),
                weatherUnit = enumOrDefault(prefs[Keys.WEATHER_UNIT], WeatherUnit.CELSIUS),
                weatherLocationMode = enumOrDefault(prefs[Keys.WEATHER_LOCATION_MODE], WeatherLocationMode.AUTO),
                manualCity = prefs[Keys.MANUAL_CITY] ?: "",
                weatherRefreshMinutes = prefs[Keys.WEATHER_REFRESH_MIN] ?: 30,
                selectedCalendarIds = calIds,
                dockAppIds = dockList,
                drawerSortOrder = enumOrDefault(prefs[Keys.DRAWER_SORT_ORDER], DrawerSortOrder.A_TO_Z),
                showAzRail = prefs[Keys.SHOW_AZ_RAIL] ?: true,
                searchAutoLaunch = prefs[Keys.SEARCH_AUTO_LAUNCH] ?: true,
                hiddenAppIds = prefs[Keys.HIDDEN_APP_IDS] ?: emptySet(),
                animationLevel = enumOrDefault(prefs[Keys.ANIMATION_LEVEL], AnimationLevel.FULL),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
            )
        }

    suspend fun getCachedWeather(): WeatherData? {
        val prefs = context.dataStore.data.catch { emit(emptyPreferences()) }.first()
        val updatedAt = prefs[Keys.CACHE_UPDATED_AT] ?: return null
        val temp = prefs[Keys.CACHE_TEMP] ?: return null
        val location = prefs[Keys.CACHE_LOCATION] ?: return null
        return WeatherData(
            temperature = temp,
            isCelsius = prefs[Keys.CACHE_IS_CELSIUS] ?: true,
            condition = enumOrDefault(prefs[Keys.CACHE_CONDITION], WeatherCondition.UNKNOWN),
            locationName = location,
            isDay = prefs[Keys.CACHE_IS_DAY] ?: true,
            updatedAtMillis = updatedAt
        )
    }

    suspend fun saveCachedWeather(data: WeatherData) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHE_TEMP] = data.temperature
            prefs[Keys.CACHE_IS_CELSIUS] = data.isCelsius
            prefs[Keys.CACHE_CONDITION] = data.condition.name
            prefs[Keys.CACHE_LOCATION] = data.locationName
            prefs[Keys.CACHE_IS_DAY] = data.isDay
            prefs[Keys.CACHE_UPDATED_AT] = data.updatedAtMillis
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun set24HourClock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_24_HOUR] = enabled }
    }

    suspend fun setShowSeconds(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun setDateFormat(format: DateFormatOption) {
        context.dataStore.edit { it[Keys.DATE_FORMAT] = format.name }
    }

    suspend fun setWeatherUnit(unit: WeatherUnit) {
        context.dataStore.edit { it[Keys.WEATHER_UNIT] = unit.name }
    }

    suspend fun setWeatherLocationMode(mode: WeatherLocationMode) {
        context.dataStore.edit { it[Keys.WEATHER_LOCATION_MODE] = mode.name }
    }

    suspend fun setManualCity(city: String) {
        context.dataStore.edit { it[Keys.MANUAL_CITY] = city.trim() }
    }

    suspend fun setWeatherRefreshMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.WEATHER_REFRESH_MIN] = minutes }
    }

    suspend fun setSelectedCalendarIds(ids: Set<Long>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_CALENDAR_IDS] = ids.map { it.toString() }.toSet()
        }
    }

    suspend fun setDockAppIds(ids: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DOCK_APP_IDS_ORDERED] = ids.take(5).joinToString("|")
        }
    }

    suspend fun setDrawerSortOrder(order: DrawerSortOrder) {
        context.dataStore.edit { it[Keys.DRAWER_SORT_ORDER] = order.name }
    }

    suspend fun setShowAzRail(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_AZ_RAIL] = enabled }
    }

    suspend fun setSearchAutoLaunch(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SEARCH_AUTO_LAUNCH] = enabled }
    }

    suspend fun hideApp(appId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_APP_IDS] ?: emptySet()
            prefs[Keys.HIDDEN_APP_IDS] = current + appId
        }
    }

    suspend fun unhideApp(appId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_APP_IDS] ?: emptySet()
            prefs[Keys.HIDDEN_APP_IDS] = current - appId
        }
    }

    suspend fun setAnimationLevel(level: AnimationLevel) {
        context.dataStore.edit { it[Keys.ANIMATION_LEVEL] = level.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
