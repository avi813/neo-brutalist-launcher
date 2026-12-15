package com.monolith.launcher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.monolith.launcher.ui.components.BrutalistArrowGlyph
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistButton
import com.monolith.launcher.ui.components.BrutalistChevronGlyph
import com.monolith.launcher.ui.components.BrutalistCloseGlyph
import com.monolith.launcher.ui.components.BrutalistDialog
import com.monolith.launcher.ui.components.BrutalistDivider
import com.monolith.launcher.ui.components.BrutalistDropdown
import com.monolith.launcher.ui.components.BrutalistRadioGroup
import com.monolith.launcher.ui.components.BrutalistStepSlider
import com.monolith.launcher.ui.components.BrutalistToggle
import com.monolith.launcher.ui.components.PaperGrainBackground
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.Haptics
import com.monolith.launcher.util.LauncherUtils

/**
 * Full-screen neo-brutalist Settings page with boxed sections, custom controls,
 * and live DataStore persistence.
 */
@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    allApps: List<AppInfo>,
    availableCalendars: List<CalendarAccount>,
    hasCalendarPermission: Boolean,
    initialOpenDockEditor: Boolean,
    onRequestCalendarPermission: () -> Unit,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    on24HourChange: (Boolean) -> Unit,
    onShowSecondsChange: (Boolean) -> Unit,
    onDateFormatChange: (DateFormatOption) -> Unit,
    onWeatherUnitChange: (WeatherUnit) -> Unit,
    onWeatherLocationModeChange: (WeatherLocationMode) -> Unit,
    onManualCitySave: (String) -> Unit,
    onWeatherRefreshChange: (Int) -> Unit,
    onToggleCalendar: (Long) -> Unit,
    onToggleDockApp: (String) -> Unit,
    onMoveDockApp: (Int, Int) -> Unit,
    onDrawerSortChange: (DrawerSortOrder) -> Unit,
    onShowAzRailChange: (Boolean) -> Unit,
    onSearchAutoLaunchChange: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onAnimationLevelChange: (AnimationLevel) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val context = LocalContext.current
    val view = LocalView.current

    var cityDraft by remember(settings.manualCity) { mutableStateOf(settings.manualCity) }
    var showDockDialog by remember { mutableStateOf(initialOpenDockEditor) }
    var showCalendarsDialog by remember { mutableStateOf(false) }
    var showHiddenDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val isDefaultHome = remember(context) { LauncherUtils.isDefaultLauncher(context) }

    LaunchedEffect(initialOpenDockEditor) {
        if (initialOpenDockEditor) showDockDialog = true
    }

    val anyDialogOpen = showDockDialog || showCalendarsDialog || showHiddenDialog || showResetConfirm
    BackHandler(enabled = !anyDialogOpen, onBack = onBack)

    PaperGrainBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = MonolithDimens.Grid2, vertical = MonolithDimens.Grid)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BrutalistButton(
                    text = "BACK",
                    onClick = onBack,
                    borderWidth = MonolithDimens.BorderMedium,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    textStyle = typography.monoLabel,
                    leadingGlyph = { fg -> BrutalistArrowGlyph(color = fg, size = 14.dp, pointLeft = true) }
                )
                BasicText(
                    text = "SETTINGS",
                    style = typography.displayMedium.copy(color = colors.ink)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            BrutalistDivider(thickness = MonolithDimens.BorderThick)
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. APPEARANCE (THEME + ACCENT)
                SettingsSection(title = "APPEARANCE") {
                    SettingLabel("THEME")
                    BrutalistRadioGroup(
                        options = ThemeMode.entries,
                        selected = settings.themeMode,
                        labelFor = { it.label },
                        onSelect = onThemeModeChange
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingLabel("ACCENT")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            val selected = preset == settings.accentPreset
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = if (selected) MonolithDimens.BorderThick else MonolithDimens.BorderMedium,
                                        color = colors.ink,
                                        shape = RectangleShape
                                    )
                                    .background(if (selected) colors.ink else colors.surface)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        Haptics.tick(view, hapticsEnabled)
                                        onAccentChange(preset)
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val swatchColor = preset.colorHex?.let { Color(it) } ?: colors.muted
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(swatchColor, RectangleShape)
                                        .border(1.dp, if (selected) colors.onInk else colors.ink, RectangleShape)
                                )
                                BasicText(
                                    text = preset.label.take(3),
                                    style = typography.monoCaption.copy(
                                        color = if (selected) colors.onInk else colors.ink
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 2. CLOCK
                SettingsSection(title = "CLOCK") {
                    SettingToggleRow(
                        label = "24-HOUR FORMAT",
                        checked = settings.is24HourClock,
                        onCheckedChange = on24HourChange
                    )
                    BrutalistDivider(thickness = 1.dp)
                    SettingToggleRow(
                        label = "SHOW SECONDS",
                        checked = settings.showSeconds,
                        onCheckedChange = onShowSecondsChange
                    )
                    BrutalistDivider(thickness = 1.dp)
                    SettingLabel("DATE FORMAT")
                    BrutalistDropdown(
                        options = DateFormatOption.entries,
                        selected = settings.dateFormat,
                        labelFor = { it.label },
                        onSelect = onDateFormatChange
                    )
                }

                // 3. WEATHER
                SettingsSection(title = "WEATHER") {
                    SettingLabel("UNITS")
                    BrutalistRadioGroup(
                        options = WeatherUnit.entries,
                        selected = settings.weatherUnit,
                        labelFor = { it.label },
                        onSelect = onWeatherUnitChange
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingLabel("LOCATION")
                    BrutalistRadioGroup(
                        options = WeatherLocationMode.entries,
                        selected = settings.weatherLocationMode,
                        labelFor = { it.label },
                        onSelect = onWeatherLocationModeChange
                    )

                    if (settings.weatherLocationMode == WeatherLocationMode.MANUAL) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                                    .background(colors.surface, RectangleShape)
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (cityDraft.isEmpty()) {
                                    BasicText(
                                        text = "CITY NAME",
                                        style = typography.monoBody.copy(color = colors.mutedText)
                                    )
                                }
                                BasicTextField(
                                    value = cityDraft,
                                    onValueChange = { cityDraft = it },
                                    singleLine = true,
                                    textStyle = typography.monoBodyBold.copy(color = colors.ink),
                                    cursorBrush = SolidColor(colors.ink),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            BrutalistButton(
                                text = "SET",
                                onClick = { onManualCitySave(cityDraft) },
                                borderWidth = MonolithDimens.BorderMedium,
                                shadowOffset = 3.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                textStyle = typography.monoLabel
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    SettingLabel("REFRESH INTERVAL")
                    BrutalistStepSlider(
                        steps = listOf(15, 30, 60, 120),
                        selected = settings.weatherRefreshMinutes,
                        labelFor = { "${it}M" },
                        onSelect = onWeatherRefreshChange
                    )
                }

                // 4. CALENDAR
                SettingsSection(title = "CALENDAR") {
                    if (!hasCalendarPermission) {
                        BrutalistButton(
                            text = "GRANT CALENDAR ACCESS",
                            onClick = onRequestCalendarPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        val selectedCount = if (settings.selectedCalendarIds.isEmpty()) {
                            "ALL (${availableCalendars.size})"
                        } else {
                            "${settings.selectedCalendarIds.size}/${availableCalendars.size}"
                        }
                        BrutalistButton(
                            text = "CALENDARS [$selectedCount]",
                            onClick = { showCalendarsDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 5. DOCK
                SettingsSection(title = "DOCK") {
                    val count = settings.dockAppIds.size
                    BrutalistButton(
                        text = "CONFIGURE DOCK [$count/5]",
                        onClick = { showDockDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 6. APP DRAWER
                SettingsSection(title = "APP DRAWER") {
                    SettingLabel("SORT ORDER")
                    BrutalistRadioGroup(
                        options = DrawerSortOrder.entries,
                        selected = settings.drawerSortOrder,
                        labelFor = { it.label },
                        onSelect = onDrawerSortChange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingToggleRow(
                        label = "SHOW A–Z RAIL",
                        checked = settings.showAzRail,
                        onCheckedChange = onShowAzRailChange
                    )
                    BrutalistDivider(thickness = 1.dp)
                    SettingToggleRow(
                        label = "SEARCH AUTO-LAUNCH",
                        checked = settings.searchAutoLaunch,
                        onCheckedChange = onSearchAutoLaunchChange
                    )
                    BrutalistDivider(thickness = 1.dp)
                    BrutalistButton(
                        text = "HIDDEN APPS [${settings.hiddenAppIds.size}]",
                        onClick = { showHiddenDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 7. MOTION & HAPTICS
                SettingsSection(title = "MOTION & HAPTICS") {
                    SettingLabel("ANIMATIONS")
                    BrutalistRadioGroup(
                        options = AnimationLevel.entries,
                        selected = settings.animationLevel,
                        labelFor = { it.label },
                        onSelect = onAnimationLevelChange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingToggleRow(
                        label = "HAPTIC FEEDBACK",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onHapticsChange
                    )
                }

                // 8. SYSTEM
                SettingsSection(title = "SYSTEM") {
                    BrutalistButton(
                        text = if (isDefaultHome) "DEFAULT LAUNCHER [ACTIVE]" else "SET DEFAULT LAUNCHER",
                        onClick = { LauncherUtils.openDefaultLauncherSettings(context) },
                        modifier = Modifier.fillMaxWidth(),
                        showAccentPip = !isDefaultHome && colors.hasAccent
                    )
                    BrutalistButton(
                        text = "RESET TO DEFAULTS",
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        inverted = true
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // DOCK EDITOR DIALOG (Choose up to 5 + reorder)
        BrutalistDialog(
            visible = showDockDialog,
            title = "DOCK [${settings.dockAppIds.size}/5]",
            onDismiss = { showDockDialog = false }
        ) {
            val appById = remember(allApps) { allApps.associateBy { it.id } }
            val currentDock = settings.dockAppIds.mapNotNull { appById[it] }

            if (currentDock.isNotEmpty()) {
                SettingLabel("ORDER")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    currentDock.forEachIndexed { index, dockApp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                                .background(colors.surfaceAlt)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BasicText(
                                text = "${index + 1}. ${dockApp.uppercaseLabel}",
                                style = typography.monoBodyBold.copy(color = colors.ink),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colors.ink)
                                        .clickable {
                                            Haptics.tick(view, hapticsEnabled)
                                            onMoveDockApp(index, index - 1)
                                        }
                                        .padding(6.dp)
                                ) {
                                    BrutalistChevronGlyph(color = colors.ink, size = 12.dp, pointUp = true)
                                }
                            }
                            if (index < currentDock.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colors.ink)
                                        .clickable {
                                            Haptics.tick(view, hapticsEnabled)
                                            onMoveDockApp(index, index + 1)
                                        }
                                        .padding(6.dp)
                                ) {
                                    BrutalistChevronGlyph(color = colors.ink, size = 12.dp, pointUp = false)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .border(1.dp, colors.ink)
                                    .clickable {
                                        Haptics.tick(view, hapticsEnabled)
                                        onToggleDockApp(dockApp.id)
                                    }
                                    .padding(6.dp)
                            ) {
                                BrutalistCloseGlyph(color = colors.ink, size = 12.dp)
                            }
                        }
                    }
                }
                BrutalistDivider(thickness = MonolithDimens.BorderMedium)
            }

            SettingLabel("ALL APPS")
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
            ) {
                items(allApps, key = { it.id }) { appInfo ->
                    val isSelected = appInfo.id in settings.dockAppIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) colors.ink else colors.surface)
                            .clickable {
                                Haptics.tick(view, hapticsEnabled)
                                onToggleDockApp(appInfo.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(
                            text = appInfo.uppercaseLabel,
                            style = typography.monoBody.copy(
                                color = if (isSelected) colors.onInk else colors.ink
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        BasicText(
                            text = if (isSelected) "ON" else "ADD",
                            style = typography.monoCaption.copy(
                                color = if (isSelected) colors.onInk else colors.mutedText
                            )
                        )
                    }
                    BrutalistDivider(thickness = 1.dp)
                }
            }
        }

        // CALENDARS DIALOG
        BrutalistDialog(
            visible = showCalendarsDialog,
            title = "CALENDARS",
            onDismiss = { showCalendarsDialog = false }
        ) {
            if (availableCalendars.isEmpty()) {
                BasicText(
                    text = "NO CALENDARS",
                    style = typography.monoLabel.copy(color = colors.mutedText)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                ) {
                    items(availableCalendars, key = { it.id }) { cal ->
                        val isSelected = settings.selectedCalendarIds.isEmpty() ||
                            cal.id in settings.selectedCalendarIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) colors.ink else colors.surface)
                                .clickable {
                                    Haptics.tick(view, hapticsEnabled)
                                    onToggleCalendar(cal.id)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                BasicText(
                                    text = cal.displayName.uppercase(),
                                    style = typography.monoBodyBold.copy(
                                        color = if (isSelected) colors.onInk else colors.ink
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (cal.accountName.isNotBlank()) {
                                    BasicText(
                                        text = cal.accountName.uppercase(),
                                        style = typography.monoCaption.copy(
                                            color = if (isSelected) colors.onInk.copy(alpha = 0.7f) else colors.mutedText
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicText(
                                text = if (isSelected) "ON" else "OFF",
                                style = typography.monoCaption.copy(
                                    color = if (isSelected) colors.onInk else colors.mutedText
                                )
                            )
                        }
                        BrutalistDivider(thickness = 1.dp)
                    }
                }
            }
        }

        // HIDDEN APPS DIALOG
        BrutalistDialog(
            visible = showHiddenDialog,
            title = "HIDDEN APPS",
            onDismiss = { showHiddenDialog = false }
        ) {
            val hiddenApps = remember(allApps, settings.hiddenAppIds) {
                allApps.filter { it.id in settings.hiddenAppIds }
            }
            if (hiddenApps.isEmpty()) {
                BasicText(
                    text = "NO HIDDEN APPS",
                    style = typography.monoLabel.copy(color = colors.mutedText)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                ) {
                    items(hiddenApps, key = { it.id }) { appInfo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BasicText(
                                text = appInfo.uppercaseLabel,
                                style = typography.monoBodyBold.copy(color = colors.ink),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            BrutalistButton(
                                text = "UNHIDE",
                                onClick = { onUnhideApp(appInfo.id) },
                                borderWidth = MonolithDimens.BorderMedium,
                                shadowOffset = 2.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                textStyle = typography.monoCaption
                            )
                        }
                        BrutalistDivider(thickness = 1.dp)
                    }
                }
            }
        }

        // RESET CONFIRM DIALOG
        BrutalistDialog(
            visible = showResetConfirm,
            title = "RESET DEFAULTS",
            onDismiss = { showResetConfirm = false }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BrutalistButton(
                    text = "CANCEL",
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.weight(1f)
                )
                BrutalistButton(
                    text = "RESET",
                    onClick = {
                        showResetConfirm = false
                        onResetDefaults()
                    },
                    inverted = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography

    BrutalistBox(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.ink)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                BasicText(
                    text = title.uppercase(),
                    style = typography.monoLabel.copy(color = colors.onInk)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingLabel(text: String) {
    BasicText(
        text = text.uppercase(),
        style = MonolithTheme.typography.monoCaption.copy(color = MonolithTheme.colors.mutedText)
    )
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BasicText(
            text = label.uppercase(),
            style = MonolithTheme.typography.monoBodyBold.copy(color = MonolithTheme.colors.ink),
            modifier = Modifier.weight(1f)
        )
        BrutalistToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            label = label
        )
    }
}
