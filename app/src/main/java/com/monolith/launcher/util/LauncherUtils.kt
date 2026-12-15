package com.monolith.launcher.util

import android.app.role.RoleManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.CalendarContract
import android.provider.Settings
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.CalendarEvent

object LauncherUtils {

    /**
     * Launches an app cleanly across both personal and work profiles.
     */
    fun launchApp(context: Context, app: AppInfo, sourceBounds: Rect? = null): Boolean {
        return try {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            if (launcherApps != null) {
                launcherApps.startMainActivity(app.componentName, app.userHandle, sourceBounds, null)
                true
            } else {
                val fallback = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = app.componentName
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Opens system App Info screen for the specified app (including work-profile apps).
     */
    fun openAppInfo(context: Context, app: AppInfo) {
        try {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            if (launcherApps != null) {
                launcherApps.startAppDetailsActivity(app.componentName, app.userHandle, null, null)
                return
            }
        } catch (_: Exception) {
            // Fall through to standard settings intent
        }
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", app.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if settings cannot be opened
        }
    }

    /**
     * Prompts system uninstall flow for an app.
     */
    fun uninstallApp(context: Context, app: AppInfo) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", app.packageName, null)
                putExtra(Intent.EXTRA_USER, app.userHandle)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if uninstall intent fails
        }
    }

    /**
     * Opens the system Default Home App chooser or Home settings screen.
     */
    fun openDefaultLauncherSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        } else {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(intent, 0)
            resolved?.activityInfo?.packageName == context.packageName
        }
    }

    /**
     * Opens a specific calendar event in the device's calendar app.
     */
    fun openCalendarEvent(context: Context, event: CalendarEvent) {
        try {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.id)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = uri
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startTimeMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endTimeMillis)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if no calendar app handles event viewing
        }
    }

    /**
     * Reads Android's system animator duration scale so we respect OS accessibility settings.
     */
    fun getSystemAnimatorScale(context: Context): Float {
        return try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
    }
}
