package com.monolith.launcher.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.WeatherCondition
import com.monolith.launcher.data.model.WeatherData
import com.monolith.launcher.data.model.WeatherLocationMode
import com.monolith.launcher.data.model.WeatherUiState
import com.monolith.launcher.data.model.WeatherUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Fetches current weather from Open-Meteo (no API key required) using coarse location
 * or manual city geocoding, with DataStore caching and configurable refresh interval.
 */
class WeatherRepository(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun fetchWeather(
        settings: LauncherSettings,
        forceRefresh: Boolean = false
    ): WeatherUiState = withContext(Dispatchers.IO) {
        val cached = settingsRepository.getCachedWeather()
        val desiredCelsius = settings.weatherUnit == WeatherUnit.CELSIUS
        val refreshWindowMs = settings.weatherRefreshMinutes.coerceAtLeast(15) * 60_000L

        if (!forceRefresh && cached != null && cached.isCelsius == desiredCelsius) {
            val age = System.currentTimeMillis() - cached.updatedAtMillis
            if (age in 0 until refreshWindowMs) {
                return@withContext WeatherUiState.Success(cached)
            }
        }

        if (!isNetworkAvailable()) {
            return@withContext WeatherUiState.Offline(cached)
        }

        val resolved: Pair<Double, Double>?
        val locationLabel: String

        if (settings.weatherLocationMode == WeatherLocationMode.MANUAL &&
            settings.manualCity.isNotBlank()
        ) {
            val geo = geocodeCity(settings.manualCity)
            if (geo == null) {
                return@withContext WeatherUiState.Error("CITY NOT FOUND", cached)
            }
            resolved = geo.first to geo.second
            locationLabel = geo.third
        } else {
            if (!hasLocationPermission()) {
                return@withContext if (settings.manualCity.isNotBlank()) {
                    val geo = geocodeCity(settings.manualCity)
                    if (geo != null) {
                        fetchForecast(geo.first, geo.second, geo.third, settings.weatherUnit, cached)
                    } else {
                        WeatherUiState.NoPermission
                    }
                } else {
                    WeatherUiState.NoPermission
                }
            }

            val loc = getCoarseLocation()
            if (loc == null) {
                return@withContext WeatherUiState.Error("NO FIX", cached)
            }
            resolved = loc.latitude to loc.longitude
            locationLabel = reverseGeocodeLabel(loc.latitude, loc.longitude)
        }

        fetchForecast(
            lat = resolved.first,
            lon = resolved.second,
            locationName = locationLabel,
            unit = settings.weatherUnit,
            cached = cached
        )
    }

    private suspend fun fetchForecast(
        lat: Double,
        lon: Double,
        locationName: String,
        unit: WeatherUnit,
        cached: WeatherData?
    ): WeatherUiState {
        return try {
            val urlStr =
                "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=${String.format(Locale.US, "%.4f", lat)}" +
                    "&longitude=${String.format(Locale.US, "%.4f", lon)}" +
                    "&current=temperature_2m,weather_code,is_day" +
                    "&temperature_unit=${unit.apiParam}"

            val json = httpGetJson(urlStr) ?: return WeatherUiState.Error("SYNC FAILED", cached)
            val current = json.optJSONObject("current")
                ?: return WeatherUiState.Error("BAD DATA", cached)

            val temp = current.optDouble("temperature_2m", Double.NaN)
            if (temp.isNaN()) return WeatherUiState.Error("BAD DATA", cached)

            val code = current.optInt("weather_code", -1)
            val isDay = current.optInt("is_day", 1) == 1

            val data = WeatherData(
                temperature = temp.roundToInt(),
                isCelsius = unit == WeatherUnit.CELSIUS,
                condition = WeatherCondition.fromWmoCode(code),
                locationName = locationName.uppercase(Locale.US),
                isDay = isDay,
                updatedAtMillis = System.currentTimeMillis()
            )
            settingsRepository.saveCachedWeather(data)
            WeatherUiState.Success(data)
        } catch (_: Exception) {
            if (!isNetworkAvailable()) {
                WeatherUiState.Offline(cached)
            } else {
                WeatherUiState.Error("SYNC FAILED", cached)
            }
        }
    }

    private fun geocodeCity(city: String): Triple<Double, Double, String>? {
        return try {
            val encoded = URLEncoder.encode(city.trim(), "UTF-8")
            val urlStr =
                "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json"
            val json = httpGetJson(urlStr) ?: return null
            val results = json.optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val name = first.optString("name", city).ifBlank { city }
            Triple(lat, lon, name)
        } catch (_: Exception) {
            null
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCoarseLocation(): Location? {
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val loc = try {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            } catch (_: Exception) {
                null
            }
            if (loc != null && (best == null || loc.time > best.time)) {
                best = loc
            }
        }
        return best
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeLabel(lat: Double, lon: Double): String {
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.US)
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    val city = addresses?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
                    if (!city.isNullOrBlank()) return city
                } else {
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    val city = addresses?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
                    if (!city.isNullOrBlank()) return city
                }
            }
        } catch (_: Exception) {
            // Fall through to coordinate string
        }
        val ns = if (lat >= 0) "N" else "S"
        val ew = if (lon >= 0) "E" else "W"
        return String.format(
            Locale.US,
            "%.1f%s %.1f%s",
            kotlin.math.abs(lat),
            ns,
            kotlin.math.abs(lon),
            ew
        )
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun httpGetJson(urlString: String): JSONObject? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body)
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }
}
