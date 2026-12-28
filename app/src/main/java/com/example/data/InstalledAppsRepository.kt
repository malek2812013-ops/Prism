package com.example.data

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class RawInstalledApp(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
)

class InstalledAppsRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, Bitmap>()

    suspend fun loadLaunchableApps(): List<RawInstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        resolveInfos
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val label = runCatching { ri.loadLabel(pm).toString() }.getOrDefault(pkg)
                val isSystem = (ri.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                RawInstalledApp(packageName = pkg, label = label.ifBlank { pkg }, isSystemApp = isSystem)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    suspend fun loadAppIconBitmap(packageName: String): Bitmap? = withContext(Dispatchers.IO) {
        iconCache[packageName]?.let { return@withContext it }
        runCatching {
            val drawable = pm.getApplicationIcon(packageName)
            drawableToBitmap(drawable, sizePx = 128).also {
                iconCache[packageName] = it
            }
        }.getOrNull()
    }

    fun launchApp(packageName: String): Boolean = runCatching {
        val launchIntent = pm.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        val options = ActivityOptions.makeCustomAnimation(
            context,
            com.example.R.anim.app_launch_enter,
            com.example.R.anim.app_launch_exit
        ).toBundle()
        context.startActivity(launchIntent, options)
        true
    }.getOrDefault(false)

    /**
     * Launches an app adjacent for Honor MagicOS / Android split-screen multitasking.
     */
    fun launchAppAdjacent(packageName: String): Boolean = runCatching {
        val launchIntent = pm.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        )
        context.startActivity(launchIntent)
        true
    }.getOrDefault(false)

    fun launchSplitPair(firstPackage: String, secondPackage: String): Boolean {
        val firstOk = launchApp(firstPackage)
        if (!firstOk) return launchAppAdjacent(secondPackage)
        // Small main-thread delay lets MagicOS bring the first task forward before launching adjacent.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            launchAppAdjacent(secondPackage)
        }, 320L)
        return true
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDefaultHomeSettings() {
        HonorCompatHelper.openDefaultHomeSettings(context)
    }

    fun isDefaultHomeLauncher(): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val ri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        ri?.activityInfo?.packageName == context.packageName
    }.getOrDefault(false)

    fun isHonorDevice(): Boolean = HonorCompatHelper.getDeviceInfo().isHonorOrHuawei

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = createBitmap(sizePx, sizePx)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
