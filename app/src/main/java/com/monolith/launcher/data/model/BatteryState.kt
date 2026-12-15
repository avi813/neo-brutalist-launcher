package com.monolith.launcher.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class BatteryState(
    val level: Int = 100,
    val isCharging: Boolean = false,
    val isFull: Boolean = false
) {
    val isLow: Boolean get() = level <= 15 && !isCharging
    val filledSegments: Int get() = ((level + 5) / 10).coerceIn(0, 10)
}
