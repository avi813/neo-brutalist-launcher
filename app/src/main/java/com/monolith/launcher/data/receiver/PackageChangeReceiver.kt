package com.monolith.launcher.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Listens for package install, removal, replacement, and change broadcasts
 * to keep the cached app list synchronized.
 */
class PackageChangeReceiver(
    private val onPackagesChanged: () -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_PACKAGE_ADDED,
            Intent.ACTION_PACKAGE_REMOVED,
            Intent.ACTION_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_CHANGED -> onPackagesChanged()
        }
    }
}
