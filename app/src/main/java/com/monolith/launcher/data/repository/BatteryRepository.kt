package com.monolith.launcher.data.repository

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.monolith.launcher.data.model.BatteryState
import com.monolith.launcher.data.receiver.BatteryReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Observes device battery level and charging state via ACTION_BATTERY_CHANGED.
 */
class BatteryRepository(context: Context) {

    private val _batteryState = MutableStateFlow(BatteryState())
    val batteryState: StateFlow<BatteryState> = _batteryState.asStateFlow()

    private val receiver = BatteryReceiver { state ->
        _batteryState.value = state
    }

    init {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        if (sticky != null) {
            _batteryState.value = BatteryReceiver.parseIntent(sticky)
        }
    }
}
