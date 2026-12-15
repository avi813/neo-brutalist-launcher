package com.monolith.launcher.data.repository

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.core.content.ContextCompat
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.receiver.PackageChangeReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Loads, caches, and observes installed launchable apps across personal and work profiles.
 * Updates live via both LauncherApps.Callback and package broadcast events.
 */
class AppRepository(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = _apps.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val launcherApps: LauncherApps? =
        context.getSystemService(LauncherApps::class.java)
    private val userManager: UserManager? =
        context.getSystemService(UserManager::class.java)

    private val packageReceiver = PackageChangeReceiver { refreshApps() }

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackageAdded(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) = refreshApps()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) = refreshApps()
    }

    init {
        registerObservers()
        refreshApps()
    }

    private fun registerObservers() {
        try {
            launcherApps?.registerCallback(launcherCallback)
        } catch (_: Exception) {
            // Fall back to package broadcast receiver
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        try {
            ContextCompat.registerReceiver(
                context,
                packageReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        } catch (_: Exception) {
            // Ignore registration failures
        }
    }

    fun refreshApps() {
        scope.launch(Dispatchers.IO) {
            val loaded = queryLaunchableApps()
            _apps.value = loaded
            _isLoaded.value = true
        }
    }

    private fun queryLaunchableApps(): List<AppInfo> {
        val lApps = launcherApps ?: return emptyList()
        val uManager = userManager ?: return emptyList()
        val selfPackage = context.packageName
        val primaryUser = Process.myUserHandle()
        val results = ArrayList<AppInfo>(64)

        val profiles = try {
            uManager.userProfiles
        } catch (_: Exception) {
            listOf(primaryUser)
        }

        for (profile in profiles) {
            val serial = uManager.getSerialNumberForUser(profile)
            val isWork = profile != primaryUser
            val activities = try {
                lApps.getActivityList(null, profile)
            } catch (_: Exception) {
                emptyList()
            }
            for (activity in activities) {
                val component = activity.componentName
                if (component.packageName == selfPackage) continue
                val label = activity.label?.toString()?.trim().orEmpty()
                if (label.isEmpty()) continue
                val id = "${component.packageName}/${component.className}/$serial"
                results.add(
                    AppInfo(
                        id = id,
                        label = label,
                        packageName = component.packageName,
                        componentName = component,
                        userHandle = profile,
                        isWorkProfile = isWork
                    )
                )
            }
        }

        return results.sortedWith(
            compareBy<AppInfo> { it.uppercaseLabel }.thenBy { it.isWorkProfile }
        )
    }
}
