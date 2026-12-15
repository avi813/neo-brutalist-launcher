package com.monolith.launcher.data.model

import android.content.ComponentName
import android.os.UserHandle
import androidx.compose.runtime.Immutable

/**
 * Immutable representation of an installed launchable application.
 * Supports personal and work-profile entries without loading any icons.
 */
@Immutable
data class AppInfo(
    val id: String,
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val userHandle: UserHandle,
    val isWorkProfile: Boolean
) {
    val uppercaseLabel: String = label.uppercase()

    val sortLetter: Char = uppercaseLabel.firstOrNull()?.let { ch ->
        if (ch in 'A'..'Z') ch else '#'
    } ?: '#'
}
