package com.monolith.launcher.data.model

import androidx.compose.runtime.Immutable

enum class WeatherCondition(val label: String) {
    CLEAR("CLEAR"),
    PARTLY_CLOUDY("PARTLY"),
    CLOUDY("CLOUDY"),
    FOG("FOG"),
    DRIZZLE("DRIZZLE"),
    RAIN("RAIN"),
    SNOW("SNOW"),
    STORM("STORM"),
    UNKNOWN("N/A");

    companion object {
        /** Maps WMO weather interpretation codes from Open-Meteo. */
        fun fromWmoCode(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1, 2 -> PARTLY_CLOUDY
            3 -> CLOUDY
            45, 48 -> FOG
            51, 53, 55, 56, 57 -> DRIZZLE
            61, 63, 65, 66, 67, 80, 81, 82 -> RAIN
            71, 73, 75, 77, 85, 86 -> SNOW
            95, 96, 99 -> STORM
            else -> UNKNOWN
        }
    }
}

@Immutable
data class WeatherData(
    val temperature: Int,
    val isCelsius: Boolean,
    val condition: WeatherCondition,
    val locationName: String,
    val isDay: Boolean,
    val updatedAtMillis: Long
)

@Immutable
sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data object NoPermission : WeatherUiState
    data class Success(val data: WeatherData, val isRefreshing: Boolean = false) : WeatherUiState
    data class Offline(val cached: WeatherData?) : WeatherUiState
    data class Error(val label: String, val cached: WeatherData?) : WeatherUiState
}
