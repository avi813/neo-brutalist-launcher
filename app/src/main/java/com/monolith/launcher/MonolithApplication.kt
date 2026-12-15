package com.monolith.launcher

import android.app.Application
import com.monolith.launcher.data.repository.AppRepository
import com.monolith.launcher.data.repository.BatteryRepository
import com.monolith.launcher.data.repository.CalendarRepository
import com.monolith.launcher.data.repository.SettingsRepository
import com.monolith.launcher.data.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Lightweight Application container owning shared launcher repositories
 * for fast cold starts and instant state sharing across Home, Drawer, and Settings.
 */
class MonolithApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var batteryRepository: BatteryRepository
        private set
    lateinit var calendarRepository: CalendarRepository
        private set
    lateinit var weatherRepository: WeatherRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        appRepository = AppRepository(this, applicationScope)
        batteryRepository = BatteryRepository(this)
        calendarRepository = CalendarRepository(this)
        weatherRepository = WeatherRepository(this, settingsRepository)
    }
}
