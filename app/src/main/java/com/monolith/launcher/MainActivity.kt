package com.monolith.launcher

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monolith.launcher.ui.drawer.AppDrawerOverlay
import com.monolith.launcher.ui.drawer.AppDrawerViewModel
import com.monolith.launcher.ui.home.HomeScreen
import com.monolith.launcher.ui.home.HomeViewModel
import com.monolith.launcher.ui.settings.SettingsScreen
import com.monolith.launcher.ui.settings.SettingsViewModel
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.LauncherUtils
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * Single-activity entry point registered as an Android HOME launcher (singleTask).
 * Coordinates HomeScreen, AppDrawerOverlay (geometric clip-path reveal),
 * and SettingsScreen (horizontal block-slide transition).
 */
class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels()
    private val drawerViewModel: AppDrawerViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    private val homeIntentEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by homeViewModel.settings.collectAsStateWithLifecycle()

            MonolithTheme(settings = settings) {
                val isDark = MonolithTheme.colors.isDark

                LaunchedEffect(isDark) {
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                }

                MonolithLauncherRoot(
                    homeViewModel = homeViewModel,
                    drawerViewModel = drawerViewModel,
                    settingsViewModel = settingsViewModel,
                    homeIntentEvents = homeIntentEvents
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.onResumeRefresh()
        settingsViewModel.refreshCalendars()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing system Home returns cleanly to the root HomeScreen
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentEvents.tryEmit(Unit)
        }
    }
}

@Composable
private fun MonolithLauncherRoot(
    homeViewModel: HomeViewModel,
    drawerViewModel: AppDrawerViewModel,
    settingsViewModel: SettingsViewModel,
    homeIntentEvents: MutableSharedFlow<Unit>
) {
    val settings by homeViewModel.settings.collectAsStateWithLifecycle()
    val batteryState by homeViewModel.batteryState.collectAsStateWithLifecycle()
    val weatherState by homeViewModel.weatherState.collectAsStateWithLifecycle()
    val calendarState by homeViewModel.calendarState.collectAsStateWithLifecycle()
    val dockApps by homeViewModel.dockApps.collectAsStateWithLifecycle()

    val drawerState by drawerViewModel.drawerState.collectAsStateWithLifecycle()
    val searchQuery by drawerViewModel.searchQuery.collectAsStateWithLifecycle()

    val allApps by settingsViewModel.allApps.collectAsStateWithLifecycle()
    val availableCalendars by settingsViewModel.availableCalendars.collectAsStateWithLifecycle()
    val hasCalendarPermission by settingsViewModel.hasCalendarPermission.collectAsStateWithLifecycle()

    val motion = MonolithTheme.motion
    val context = androidx.compose.ui.platform.LocalContext.current

    var isDrawerOpen by remember { mutableStateOf(false) }
    var drawerOriginBounds by remember { mutableStateOf<Rect?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var openSettingsToDock by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            homeViewModel.refreshWeather(forceRefresh = true)
        }
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            homeViewModel.refreshCalendar()
            settingsViewModel.refreshCalendars()
        }
    }

    LaunchedEffect(Unit) {
        homeIntentEvents.collect {
            isDrawerOpen = false
            isSettingsOpen = false
            openSettingsToDock = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            settings = settings,
            batteryState = batteryState,
            weatherState = weatherState,
            calendarState = calendarState,
            dockApps = dockApps,
            onRefreshWeather = { homeViewModel.refreshWeather(forceRefresh = true) },
            onRequestLocationPermission = {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            },
            onRequestCalendarPermission = {
                calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
            },
            onEventClick = { event -> LauncherUtils.openCalendarEvent(context, event) },
            onOpenDrawer = { origin ->
                drawerOriginBounds = origin
                isDrawerOpen = true
            },
            onOpenSettings = { openDock ->
                openSettingsToDock = openDock
                isSettingsOpen = true
            }
        )

        // Dedicated full-screen Settings page with horizontal block-slide transition
        AnimatedVisibility(
            visible = isSettingsOpen,
            enter = slideInHorizontally(
                animationSpec = tween(
                    durationMillis = motion.transitionMs,
                    easing = MonolithMotion.CrispEaseOut
                ),
                initialOffsetX = { fullWidth -> fullWidth }
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(
                    durationMillis = motion.transitionMs,
                    easing = MonolithMotion.CrispEaseOut
                ),
                targetOffsetX = { fullWidth -> fullWidth }
            )
        ) {
            SettingsScreen(
                settings = settings,
                allApps = allApps,
                availableCalendars = availableCalendars,
                hasCalendarPermission = hasCalendarPermission,
                initialOpenDockEditor = openSettingsToDock,
                onRequestCalendarPermission = {
                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                },
                onBack = {
                    isSettingsOpen = false
                    openSettingsToDock = false
                },
                onThemeModeChange = settingsViewModel::setThemeMode,
                onAccentChange = settingsViewModel::setAccentPreset,
                on24HourChange = settingsViewModel::set24HourClock,
                onShowSecondsChange = settingsViewModel::setShowSeconds,
                onDateFormatChange = settingsViewModel::setDateFormat,
                onWeatherUnitChange = settingsViewModel::setWeatherUnit,
                onWeatherLocationModeChange = settingsViewModel::setWeatherLocationMode,
                onManualCitySave = { city ->
                    settingsViewModel.setManualCity(city)
                    homeViewModel.refreshWeather(forceRefresh = true)
                },
                onWeatherRefreshChange = settingsViewModel::setWeatherRefreshMinutes,
                onToggleCalendar = settingsViewModel::toggleCalendarSelection,
                onToggleDockApp = settingsViewModel::toggleDockApp,
                onMoveDockApp = settingsViewModel::moveDockApp,
                onDrawerSortChange = settingsViewModel::setDrawerSortOrder,
                onShowAzRailChange = settingsViewModel::setShowAzRail,
                onSearchAutoLaunchChange = settingsViewModel::setSearchAutoLaunch,
                onUnhideApp = settingsViewModel::unhideApp,
                onAnimationLevelChange = settingsViewModel::setAnimationLevel,
                onHapticsChange = settingsViewModel::setHapticsEnabled,
                onResetDefaults = settingsViewModel::resetToDefaults
            )
        }

        // Full-screen App Drawer overlay (opens ONLY via APPS button)
        AppDrawerOverlay(
            visible = isDrawerOpen,
            originBounds = drawerOriginBounds,
            drawerState = drawerState,
            searchQuery = searchQuery,
            settings = settings,
            onSearchChange = drawerViewModel::updateSearch,
            onClearSearch = drawerViewModel::clearSearch,
            onHideApp = drawerViewModel::hideApp,
            onDismiss = { isDrawerOpen = false }
        )
    }
}
