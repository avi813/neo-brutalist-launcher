package com.monolith.launcher.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.BatteryState
import com.monolith.launcher.data.model.CalendarEvent
import com.monolith.launcher.data.model.CalendarUiState
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.WeatherUiState
import com.monolith.launcher.ui.components.BrutalistArrowGlyph
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistButton
import com.monolith.launcher.ui.components.BrutalistContextSheet
import com.monolith.launcher.ui.components.BrutalistSlidersGlyph
import com.monolith.launcher.ui.components.PaperGrainBackground
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.ui.widgets.BatteryWidget
import com.monolith.launcher.ui.widgets.CalendarWidget
import com.monolith.launcher.ui.widgets.ClockWidget
import com.monolith.launcher.ui.widgets.WeatherWidget
import com.monolith.launcher.util.Haptics
import com.monolith.launcher.util.LauncherUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Single, calm, one-screen modular home grid.
 * No swipe-up gesture for the drawer; opens ONLY via the boxed APPS button.
 * Long-press on empty space opens the brutalist context sheet (Settings, Edit Dock).
 */
@Composable
fun HomeScreen(
    settings: LauncherSettings,
    batteryState: BatteryState,
    weatherState: WeatherUiState,
    calendarState: CalendarUiState,
    dockApps: List<AppInfo>,
    onRefreshWeather: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onEventClick: (CalendarEvent) -> Unit,
    onOpenDrawer: (Rect?) -> Unit,
    onOpenSettings: (openDockEditor: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var appsButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var showContextSheet by remember { mutableStateOf(false) }

    // Blocky expand transition when launching an app from the dock
    var launchingRect by remember { mutableStateOf<Rect?>(null) }
    val launchExpand = remember { Animatable(0f) }

    fun launchDockApp(app: AppInfo, bounds: Rect?) {
        Haptics.press(view, hapticsEnabled)
        scope.launch {
            if (motion.isEnabled && bounds != null) {
                launchingRect = bounds
                launchExpand.snapTo(0f)
                launchExpand.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 170, easing = MonolithMotion.CrispEaseOut)
                )
            }
            val androidRect = bounds?.let {
                android.graphics.Rect(
                    it.left.toInt(),
                    it.top.toInt(),
                    it.right.toInt(),
                    it.bottom.toInt()
                )
            }
            LauncherUtils.launchApp(context, app, androidRect)
            delay(50)
            launchingRect = null
            launchExpand.snapTo(0f)
        }
    }

    PaperGrainBackground(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(hapticsEnabled) {
                detectTapGestures(
                    onLongPress = {
                        Haptics.longPress(view, hapticsEnabled)
                        showContextSheet = true
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = MonolithDimens.Grid2, vertical = MonolithDimens.Grid2),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Scrollable upper module grid (fits on one screen on standard phones, safe on compact screens)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. CLOCK MODULE
                ClockWidget(
                    is24Hour = settings.is24HourClock,
                    showSeconds = settings.showSeconds,
                    dateFormat = settings.dateFormat
                )

                // 2. WEATHER + BATTERY ROW
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeatherWidget(
                        state = weatherState,
                        onRefresh = onRefreshWeather,
                        onRequestLocationPermission = onRequestLocationPermission,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    )
                    BatteryWidget(
                        state = batteryState,
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                    )
                }

                // 3. CALENDAR MODULE
                CalendarWidget(
                    state = calendarState,
                    is24Hour = settings.is24HourClock,
                    onEventClick = onEventClick,
                    onRequestCalendarPermission = onRequestCalendarPermission
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Dock + APPS / SETTINGS Control Row
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 4. TEXT-ONLY DOCK MODULE (4-5 favorite apps)
                DockModule(
                    apps = dockApps,
                    onLaunchApp = { app, bounds -> launchDockApp(app, bounds) },
                    onEditDock = { onOpenSettings(true) }
                )

                // 5. ACTION BAR: Clearly boxed APPS button + small SETTINGS button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrutalistButton(
                        text = "APPS",
                        onClick = { onOpenDrawer(appsButtonBounds) },
                        textStyle = typography.displaySmall,
                        showAccentPip = colors.hasAccent,
                        trailingGlyph = { fg -> BrutalistArrowGlyph(color = fg, size = 18.dp) },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { coords ->
                                appsButtonBounds = coords.boundsInRoot()
                            }
                    )

                    BrutalistButton(
                        text = "CFG",
                        onClick = { onOpenSettings(false) },
                        textStyle = typography.monoLabel,
                        leadingGlyph = { fg -> BrutalistSlidersGlyph(color = fg, size = 16.dp) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
                        accessibilityLabel = "Settings"
                    )
                }
            }
        }

        // Blocky launch expand overlay for dock taps
        val expandRect = launchingRect
        if (expandRect != null) {
            val t = launchExpand.value
            val expandShape = remember(t, expandRect) {
                GenericShape { size, _ ->
                    addRect(
                        Rect(
                            left = lerp(expandRect.left, 0f, t),
                            top = lerp(expandRect.top, 0f, t),
                            right = lerp(expandRect.right, size.width, t),
                            bottom = lerp(expandRect.bottom, size.height, t)
                        )
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        clip = true
                        shape = expandShape
                    }
                    .background(colors.ink)
            )
        }

        // Long-press empty home space context sheet
        BrutalistContextSheet(
            visible = showContextSheet,
            title = "HOME",
            onDismiss = { showContextSheet = false }
        ) {
            BrutalistButton(
                text = "SETTINGS",
                onClick = {
                    showContextSheet = false
                    onOpenSettings(false)
                },
                modifier = Modifier.fillMaxWidth()
            )
            BrutalistButton(
                text = "EDIT DOCK",
                onClick = {
                    showContextSheet = false
                    onOpenSettings(true)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockModule(
    apps: List<AppInfo>,
    onLaunchApp: (AppInfo, Rect?) -> Unit,
    onEditDock: () -> Unit
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current

    BrutalistBox(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Dock" }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceAlt)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = "DOCK",
                    style = typography.monoCaption.copy(color = colors.mutedText)
                )
                BasicText(
                    text = "[${apps.size}]",
                    style = typography.monoCaption.copy(color = colors.mutedText)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(MonolithDimens.BorderMedium)
                    .background(colors.ink)
            )

            if (apps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                Haptics.press(view, hapticsEnabled)
                                onEditDock()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = "NO DOCK APPS",
                        style = typography.monoLabel.copy(color = colors.mutedText)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    apps.forEachIndexed { index, app ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        var cellBounds by remember { mutableStateOf<Rect?>(null) }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .onGloballyPositioned { coords -> cellBounds = coords.boundsInRoot() }
                                .background(if (isPressed) colors.ink else colors.surface, RectangleShape)
                                .combinedClickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onLaunchApp(app, cellBounds) },
                                    onLongClick = {
                                        Haptics.longPress(view, hapticsEnabled)
                                        onEditDock()
                                    }
                                )
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicText(
                                text = app.uppercaseLabel,
                                style = typography.monoLabel.copy(
                                    color = if (isPressed) colors.onInk else colors.ink
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (index < apps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(MonolithDimens.BorderMedium)
                                    .fillMaxHeight()
                                    .background(colors.ink)
                            )
                        }
                    }
                }
            }
        }
    }
}
