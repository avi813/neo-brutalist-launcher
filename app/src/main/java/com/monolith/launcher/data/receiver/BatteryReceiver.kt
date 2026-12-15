package com.monolith.launcher.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import com.monolith.launcher.data.model.BatteryState

/**
 * Listens for ACTION_BATTERY_CHANGED sticky broadcasts and emits normalized BatteryState updates.
 */
class BatteryReceiver(
    private val onBatteryChanged: (BatteryState) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_BATTERY_CHANGED) return
        onBatteryChanged(parseIntent(intent))
    }

    companion object {
        fun parseIntent(intent: Intent): BatteryState {
            val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val rawScale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val level = if (rawLevel >= 0) ((rawLevel * 100) / rawScale).coerceIn(0, 100) else 0
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val isFull = status == BatteryManager.BATTERY_STATUS_FULL
            return BatteryState(level = level, isCharging = isCharging, isFull = isFull)
        }
    }
}
