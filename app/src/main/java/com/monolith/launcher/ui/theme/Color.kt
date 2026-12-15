package com.monolith.launcher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.monolith.launcher.data.model.AccentPreset

@Immutable
data class MonolithColors(
    val isDark: Boolean,
    val paper: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val muted: Color,
    val mutedText: Color,
    val ink: Color,
    val onInk: Color,
    val shadow: Color,
    val accent: Color,
    val onAccent: Color,
    val hasAccent: Boolean
)

object MonolithPalette {
    val LightPaper = Color(0xFFEDE8DF)
    val LightSurfaceAlt = Color(0xFFE1DBD0)
    val LightMuted = Color(0xFFB5AFA4)
    val LightMutedText = Color(0xFF4F4C46) // >= 4.5:1 contrast on #EDE8DF
    val LightInk = Color(0xFF111111)

    val DarkPaper = Color(0xFF111111)
    val DarkSurfaceAlt = Color(0xFF1C1C1C)
    val DarkMuted = Color(0xFF3A3834)
    val DarkMutedText = Color(0xFFA8A39A) // >= 4.5:1 contrast on #111111
    val DarkInk = Color(0xFFEDE8DF)
    val DarkShadow = Color(0xFF2B2926)

    val SignalRed = Color(0xFFFF3B1F)

    fun create(isDark: Boolean, accentPreset: AccentPreset): MonolithColors {
        val rawAccent = accentPreset.colorHex?.let { Color(it) }
        return if (!isDark) {
            val accent = rawAccent ?: LightInk
            MonolithColors(
                isDark = false,
                paper = LightPaper,
                surface = LightPaper,
                surfaceAlt = LightSurfaceAlt,
                muted = LightMuted,
                mutedText = LightMutedText,
                ink = LightInk,
                onInk = LightPaper,
                shadow = LightInk,
                accent = accent,
                onAccent = LightPaper,
                hasAccent = rawAccent != null
            )
        } else {
            val accent = rawAccent ?: DarkInk
            MonolithColors(
                isDark = true,
                paper = DarkPaper,
                surface = DarkPaper,
                surfaceAlt = DarkSurfaceAlt,
                muted = DarkMuted,
                mutedText = DarkMutedText,
                ink = DarkInk,
                onInk = DarkPaper,
                shadow = DarkShadow,
                accent = accent,
                onAccent = DarkPaper,
                hasAccent = rawAccent != null
            )
        }
    }
}
