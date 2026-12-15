package com.monolith.launcher.data.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    LIGHT("LIGHT"),
    DARK("DARK"),
    SYSTEM("SYSTEM")
}

enum class AccentPreset(val label: String, val colorHex: Long?) {
    SIGNAL("SIGNAL", 0xFFFF3B1F),
    COBALT("COBALT", 0xFF0047FF),
    ACID("ACID", 0xFF00A846),
    AMBER("AMBER", 0xFFD98200),
    MAGENTA("MAGENTA", 0xFFD8005E),
    OFF("OFF", null)
}

enum class DateFormatOption(val label: String, val pattern: String) {
    EEE_DD_MMM("DAY DD MON", "EEE dd MMM"),
    ISO_YYYY_MM_DD("YYYY-MM-DD", "yyyy-MM-dd"),
    DD_MM_YYYY("DD/MM/YYYY", "dd/MM/yyyy"),
    MMM_DD_YYYY("MON DD YYYY", "MMM dd yyyy")
}

enum class WeatherUnit(val label: String, val apiParam: String, val symbol: String) {
    CELSIUS("°C", "celsius", "°C"),
    FAHRENHEIT("°F", "fahrenheit", "°F")
}

enum class WeatherLocationMode(val label: String) {
    AUTO("AUTO"),
    MANUAL("MANUAL")
}

enum class DrawerSortOrder(val label: String) {
    A_TO_Z("A–Z"),
    Z_TO_A("Z–A")
}

enum class AnimationLevel(val label: String) {
    FULL("FULL"),
    REDUCED("REDUCED"),
    OFF("OFF")
}

@Immutable
data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentPreset: AccentPreset = AccentPreset.SIGNAL,
    val is24HourClock: Boolean = true,
    val showSeconds: Boolean = false,
    val dateFormat: DateFormatOption = DateFormatOption.EEE_DD_MMM,
    val weatherUnit: WeatherUnit = WeatherUnit.CELSIUS,
    val weatherLocationMode: WeatherLocationMode = WeatherLocationMode.AUTO,
    val manualCity: String = "",
    val weatherRefreshMinutes: Int = 30,
    val selectedCalendarIds: Set<Long> = emptySet(),
    val dockAppIds: List<String> = emptyList(),
    val drawerSortOrder: DrawerSortOrder = DrawerSortOrder.A_TO_Z,
    val showAzRail: Boolean = true,
    val searchAutoLaunch: Boolean = true,
    val hiddenAppIds: Set<String> = emptySet(),
    val animationLevel: AnimationLevel = AnimationLevel.FULL,
    val hapticsEnabled: Boolean = true
)
