package com.example.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent

/**
 * Manages the real Android `AppWidgetHost` lifecycle so users can pick, bind,
 * render, and remove genuine system & third-party AppWidgets on PrismLock Home.
 */
object HomeAppWidgetManager {
    const val HOST_ID = 0x5052_4C4B // "PRLK"

    @Volatile
    private var host: AppWidgetHost? = null

    fun getHost(context: Context): AppWidgetHost =
        host ?: synchronized(this) {
            host ?: AppWidgetHost(context.applicationContext, HOST_ID).also { host = it }
        }

    fun getManager(context: Context): AppWidgetManager =
        AppWidgetManager.getInstance(context.applicationContext)

    fun startListening(context: Context) {
        runCatching { getHost(context).startListening() }
    }

    fun stopListening(context: Context) {
        runCatching { getHost(context).stopListening() }
    }

    fun createPickIntent(context: Context): Pair<Int, Intent> {
        val h = getHost(context)
        val appWidgetId = h.allocateAppWidgetId()
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        return appWidgetId to intent
    }

    fun deleteWidgetId(context: Context, appWidgetId: Int) {
        if (appWidgetId > 0) {
            runCatching { getHost(context).deleteAppWidgetId(appWidgetId) }
        }
    }
}
