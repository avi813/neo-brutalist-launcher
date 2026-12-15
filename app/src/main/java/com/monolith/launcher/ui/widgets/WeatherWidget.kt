package com.monolith.launcher.ui.widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monolith.launcher.data.model.WeatherCondition
import com.monolith.launcher.data.model.WeatherData
import com.monolith.launcher.data.model.WeatherUiState
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistWeatherGlyph
import com.monolith.launcher.ui.components.PermissionGate
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme

/**
 * Open-Meteo weather module: giant display temperature, short condition word,
 * location label, minimal geometric glyph, and tap-to-refresh mechanical animation.
 */
@Composable
fun WeatherWidget(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion

    val refreshRotation = remember { Animatable(0f) }
    val isRefreshing = state is WeatherUiState.Loading ||
        (state is WeatherUiState.Success && state.isRefreshing)

    LaunchedEffect(isRefreshing) {
        if (isRefreshing && motion.isEnabled) {
            refreshRotation.snapTo(0f)
            refreshRotation.animateTo(
                targetValue = 180f,
                animationSpec = tween(durationMillis = motion.transitionMs, easing = MonolithMotion.CrispEaseOut)
            )
            refreshRotation.snapTo(0f)
        }
    }

    BrutalistBox(
        modifier = modifier.semantics { contentDescription = "Weather" },
        onClick = if (state !is WeatherUiState.NoPermission) onRefresh else null
    ) { isInvertedVisual ->
        val fg = if (isInvertedVisual) colors.onInk else colors.ink
        val mutedFg = if (isInvertedVisual) colors.onInk.copy(alpha = 0.72f) else colors.mutedText

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MonolithDimens.Grid2),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            when (state) {
                WeatherUiState.Loading -> {
                    BasicText(
                        text = "WEATHER",
                        style = typography.monoLabel.copy(color = mutedFg)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BasicText(
                        text = "SYNC",
                        style = typography.displayLarge.copy(color = fg)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicText(
                        text = "LOADING",
                        style = typography.monoCaption.copy(color = mutedFg)
                    )
                }

                WeatherUiState.NoPermission -> {
                    BasicText(
                        text = "WEATHER",
                        style = typography.monoLabel.copy(color = mutedFg)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PermissionGate(
                        permissionLabel = "NO LOCATION",
                        onRequestPermission = onRequestLocationPermission
                    )
                }

                is WeatherUiState.Success -> {
                    WeatherContent(
                        data = state.data,
                        statusTag = if (state.isRefreshing) "SYNC" else null,
                        fg = fg,
                        mutedFg = mutedFg,
                        glyphRotation = refreshRotation.value
                    )
                }

                is WeatherUiState.Offline -> {
                    if (state.cached != null) {
                        WeatherContent(
                            data = state.cached,
                            statusTag = "OFFLINE",
                            fg = fg,
                            mutedFg = mutedFg,
                            glyphRotation = refreshRotation.value
                        )
                    } else {
                        BasicText(
                            text = "WEATHER",
                            style = typography.monoLabel.copy(color = mutedFg)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BasicText(
                            text = "--°",
                            style = typography.displayLarge.copy(color = fg)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        BasicText(
                            text = "OFFLINE",
                            style = typography.monoCaption.copy(color = mutedFg)
                        )
                    }
                }

                is WeatherUiState.Error -> {
                    if (state.cached != null) {
                        WeatherContent(
                            data = state.cached,
                            statusTag = state.label,
                            fg = fg,
                            mutedFg = mutedFg,
                            glyphRotation = refreshRotation.value
                        )
                    } else {
                        BasicText(
                            text = "WEATHER",
                            style = typography.monoLabel.copy(color = mutedFg)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BasicText(
                            text = "--°",
                            style = typography.displayLarge.copy(color = fg)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        BasicText(
                            text = state.label.uppercase(),
                            style = typography.monoCaption.copy(color = mutedFg)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherContent(
    data: WeatherData,
    statusTag: String?,
    fg: androidx.compose.ui.graphics.Color,
    mutedFg: androidx.compose.ui.graphics.Color,
    glyphRotation: Float
) {
    val typography = MonolithTheme.typography
    val unitSymbol = if (data.isCelsius) "°C" else "°F"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        BasicText(
            text = statusTag ?: data.condition.label,
            style = typography.monoLabel.copy(color = mutedFg),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        BrutalistWeatherGlyph(
            condition = data.condition,
            color = fg,
            size = 28.dp,
            modifier = Modifier.graphicsLayer { rotationZ = glyphRotation }
        )
    }

    Spacer(modifier = Modifier.height(4.dp))

    BasicText(
        text = "${data.temperature}$unitSymbol",
        style = typography.displayLarge.copy(color = fg),
        maxLines = 1
    )

    Spacer(modifier = Modifier.height(6.dp))

    BasicText(
        text = data.locationName,
        style = typography.monoCaption.copy(color = mutedFg),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
