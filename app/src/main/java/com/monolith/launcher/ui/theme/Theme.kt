package com.monolith.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.monolith.launcher.data.model.AccentPreset
import com.monolith.launcher.data.model.AnimationLevel
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.data.model.ThemeMode
import com.monolith.launcher.util.LauncherUtils

val LocalMonolithColors = staticCompositionLocalOf {
    MonolithPalette.create(isDark = false, accentPreset = AccentPreset.SIGNAL)
}

val LocalMonolithTypography = staticCompositionLocalOf { MonolithTypography() }

val LocalMonolithMotion = staticCompositionLocalOf { MonolithMotion(AnimationLevel.FULL) }

val LocalHapticsEnabled = staticCompositionLocalOf { true }

object MonolithDimens {
    val Grid = 8.dp
    val Grid2 = 16.dp
    val Grid3 = 24.dp
    val BorderThick = 3.dp
    val BorderMedium = 2.dp
    val ShadowOffset = 4.dp
    val ShadowOffsetLarge = 6.dp
}

object MonolithTheme {
    val colors: MonolithColors
        @Composable @ReadOnlyComposable get() = LocalMonolithColors.current

    val typography: MonolithTypography
        @Composable @ReadOnlyComposable get() = LocalMonolithTypography.current

    val motion: MonolithMotion
        @Composable @ReadOnlyComposable get() = LocalMonolithMotion.current

    val hapticsEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalHapticsEnabled.current
}

@Composable
fun MonolithTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val systemAnimScale = remember(context) { LauncherUtils.getSystemAnimatorScale(context) }

    val colors = remember(isDark, settings.accentPreset) {
        MonolithPalette.create(isDark = isDark, accentPreset = settings.accentPreset)
    }
    val typography = remember { MonolithTypography() }
    val motion = remember(settings.animationLevel, systemAnimScale) {
        MonolithMotion.resolve(settings.animationLevel, systemAnimScale)
    }

    CompositionLocalProvider(
        LocalMonolithColors provides colors,
        LocalMonolithTypography provides typography,
        LocalMonolithMotion provides motion,
        LocalHapticsEnabled provides settings.hapticsEnabled,
        content = content
    )
}
