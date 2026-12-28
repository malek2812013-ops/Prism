package com.example.data

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

data class HonorDeviceInfo(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val magicOsVersion: String?,
    val isHonorOrHuawei: Boolean,
)

data class HonorHealthStatus(
    val isDefaultHome: Boolean,
    val isBatteryUnrestricted: Boolean,
    val canDrawOverlays: Boolean,
    val notificationsEnabled: Boolean,
    val isNotificationListenerEnabled: Boolean = false,
)

/**
 * Real Honor / MagicOS compatibility helper.
 * Detects MagicOS safely, checks live system states, and launches Honor-specific
 * System Manager screens with graceful fallback to standard Android Settings.
 */
object HonorCompatHelper {

    fun getDeviceInfo(): HonorDeviceInfo {
        val mfg = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty()
        val isHonor = mfg.equals("HONOR", ignoreCase = true) ||
            brand.equals("HONOR", ignoreCase = true) ||
            mfg.equals("HUAWEI", ignoreCase = true)
        val magicVer = readSystemProperty("ro.build.version.magic")
            ?: readSystemProperty("ro.build.version.emui")
        return HonorDeviceInfo(
            manufacturer = mfg.ifBlank { "Android" },
            model = Build.MODEL.orEmpty().ifBlank { "Phone" },
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            magicOsVersion = magicVer?.takeIf { it.isNotBlank() },
            isHonorOrHuawei = isHonor,
        )
    }

    fun isNotificationListenerEnabled(context: Context): Boolean = runCatching {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        flat.contains(context.packageName)
    }.getOrDefault(false)

    fun checkHealth(context: Context, isDefaultHome: Boolean): HonorHealthStatus {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryUnrestricted = runCatching {
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        }.getOrDefault(false)
        val overlays = runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)
        val notifEnabled = runCatching {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(true)
        return HonorHealthStatus(
            isDefaultHome = isDefaultHome,
            isBatteryUnrestricted = batteryUnrestricted,
            canDrawOverlays = overlays,
            notificationsEnabled = notifEnabled,
            isNotificationListenerEnabled = isNotificationListenerEnabled(context),
        )
    }

    fun openBatteryOptimizationSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )
        return startFirstAvailable(context, candidates)
    }

    /**
     * Opens Honor MagicOS App Launch / Startup Manager so PrismLock isn't killed in background.
     * Falls back cleanly to standard App Info on non-Honor or restricted MagicOS versions.
     */
    fun openHonorAppLaunchManager(context: Context): Boolean {
        val honorComponents = listOf(
            ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
            ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.appcontrol.activity.StartupAppControlActivity"),
            ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.optimize.process.ProtectActivity"),
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity"),
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
        )
        val intents = honorComponents.map { Intent().setComponent(it) } + listOf(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )
        return startFirstAvailable(context, intents)
    }

    fun openOverlayPermissionSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")),
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )
        return startFirstAvailable(context, candidates)
    }

    fun openNotificationSettings(context: Context): Boolean {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                add(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                )
            }
            add(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            )
        }
        return startFirstAvailable(context, candidates)
    }

    fun openNotificationListenerSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        return startFirstAvailable(context, candidates)
    }

    fun openLiveWallpaperPicker(context: Context, serviceComponent: ComponentName): Boolean {
        val candidates = listOf(
            Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, serviceComponent)
            },
            Intent(android.app.WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER),
            Intent(Settings.ACTION_DISPLAY_SETTINGS),
        )
        return startFirstAvailable(context, candidates)
    }

    fun openDisplaySettings(context: Context): Boolean =
        startFirstAvailable(context, listOf(Intent(Settings.ACTION_DISPLAY_SETTINGS), Intent(Settings.ACTION_SETTINGS)))

    fun openDefaultHomeSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        return startFirstAvailable(context, candidates)
    }

    /**
     * Expands the system notification shade for Good Lock's swipe-down gesture.
     * Uses Android's standard StatusBarManager service safely with reflection fallback.
     */
    @SuppressLint("WrongConstant", "PrivateApi")
    fun expandNotificationShade(context: Context): Boolean = runCatching {
        val service = context.getSystemService("statusbar") ?: return false
        val statusBarManager = Class.forName("android.app.StatusBarManager")
        val method = statusBarManager.getMethod("expandNotificationsPanel")
        method.invoke(service)
        true
    }.getOrDefault(false)

    private fun startFirstAvailable(context: Context, intents: List<Intent>): Boolean {
        for (intent in intents) {
            val ok = runCatching {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }

    @SuppressLint("PrivateApi")
    private fun readSystemProperty(key: String): String? = runCatching {
        val clazz = Class.forName("android.os.SystemProperties")
        val get = clazz.getMethod("get", String::class.java, String::class.java)
        (get.invoke(null, key, "") as? String)?.takeIf { it.isNotBlank() }
    }.getOrNull()
}
