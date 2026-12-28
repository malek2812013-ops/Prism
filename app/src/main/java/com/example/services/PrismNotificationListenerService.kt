package com.example.services

import android.annotation.SuppressLint
import android.app.Notification
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.example.data.LauncherPreferences
import com.example.models.EdgeLightingConfig
import com.example.models.EdgeLightingEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class EdgeLightingEvent(
    val id: Long = System.currentTimeMillis(),
    val appName: String,
    val title: String,
)

object EdgeLightingBus {
    private val _events = MutableSharedFlow<EdgeLightingEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<EdgeLightingEvent> = _events.asSharedFlow()

    fun emit(event: EdgeLightingEvent) {
        _events.tryEmit(event)
    }
}

/**
 * Real NotificationListenerService powering Good Lock-style Edge Lighting+.
 * Emits events to PrismLock's Compose overlay when visible, and optionally draws
 * a lightweight hardware-free system overlay edge glow over other apps when the user
 * grants "Display over other apps".
 */
class PrismNotificationListenerService : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastEmitMs = 0L

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn ?: return
        if (sbn.packageName == packageName || sbn.isOngoing) return
        val now = System.currentTimeMillis()
        if (now - lastEmitMs < 600L) return
        lastEmitMs = now

        val notif = sbn.notification ?: return
        val extras = notif.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val appName = runCatching {
            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault("Notification")

        EdgeLightingBus.emit(EdgeLightingEvent(id = now, appName = appName, title = title))

        scope.launch {
            val cfg = runCatching { LauncherPreferences(applicationContext).edgeLightingConfig.first() }.getOrNull() ?: return@launch
            if (cfg.enabled && cfg.systemOverlayEnabled && Settings.canDrawOverlays(applicationContext)) {
                showSystemEdgeOverlay(applicationContext, cfg)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    private fun showSystemEdgeOverlay(context: Context, config: EdgeLightingConfig) {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        val density = context.resources.displayMetrics.density
        val overlayView = EdgeGlowNativeView(context, config, density)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        val added = runCatching {
            wm.addView(overlayView, params)
            true
        }.getOrDefault(false)
        if (!added) return

        val durationMs = (config.durationSeconds.coerceIn(1.5f, 8f) * 1000f).toLong()
        Handler(Looper.getMainLooper()).postDelayed({
            runCatching { wm.removeViewImmediate(overlayView) }
        }, durationMs)
    }
}

@SuppressLint("ViewConstructor")
private class EdgeGlowNativeView(
    context: Context,
    private val config: EdgeLightingConfig,
    private val density: Float,
) : View(context) {
    private val startMs = System.currentTimeMillis()
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val elapsed = (System.currentTimeMillis() - startMs) / 1000f
        val dur = config.durationSeconds.coerceIn(1.5f, 8f)
        if (elapsed >= dur) return

        val fade = when {
            elapsed < 0.25f -> elapsed / 0.25f
            elapsed > dur - 0.55f -> ((dur - elapsed) / 0.55f).coerceIn(0f, 1f)
            else -> 1f
        }
        val phase = (elapsed * config.speed * 0.65f) % 1f
        val strokePx = config.strokeWidthDp * density
        val radiusPx = config.cornerRadiusDp * density
        val c1 = config.colorHex.toInt()
        val c2 = config.secondaryColorHex.toInt()

        val shader: Shader = if (config.useRainbow || config.effect == EdgeLightingEffect.RAINBOW_FLOW) {
            SweepGradient(
                w / 2f, h / 2f,
                intArrayOf(
                    Color.parseColor("#38BDF8"),
                    Color.parseColor("#818CF8"),
                    Color.parseColor("#E879F9"),
                    Color.parseColor("#FB7185"),
                    Color.parseColor("#F59E0B"),
                    Color.parseColor("#34D399"),
                    Color.parseColor("#38BDF8"),
                ),
                null
            ).apply {
                val m = android.graphics.Matrix()
                m.setRotate(phase * 360f, w / 2f, h / 2f)
                setLocalMatrix(m)
            }
        } else {
            val rad = phase * 2f * PI.toFloat()
            LinearGradient(
                w * (0.5f + 0.5f * cos(rad)), 0f,
                w * (0.5f - 0.5f * cos(rad)), h,
                c1, c2, Shader.TileMode.CLAMP
            )
        }

        val rect = RectF(strokePx / 2f, strokePx / 2f, w - strokePx / 2f, h - strokePx / 2f)
        val pulse = if (config.effect == EdgeLightingEffect.NEON_PULSE) (0.45f + 0.55f * sin(phase * 4f * PI).toFloat().coerceAtLeast(0f)) else 1f
        val alpha = (255 * fade * config.glowIntensity * pulse).toInt().coerceIn(0, 255)

        glowPaint.shader = shader
        glowPaint.strokeWidth = strokePx * 2.6f
        glowPaint.alpha = (alpha * 0.34f).toInt()
        strokePaint.shader = shader
        strokePaint.strokeWidth = strokePx
        strokePaint.alpha = alpha

        if (config.effect == EdgeLightingEffect.DUAL_SIDE) {
            canvas.drawLine(strokePx, h * 0.14f, strokePx, h * 0.86f, glowPaint)
            canvas.drawLine(w - strokePx, h * 0.14f, w - strokePx, h * 0.86f, glowPaint)
            canvas.drawLine(strokePx, h * 0.14f, strokePx, h * 0.86f, strokePaint)
            canvas.drawLine(w - strokePx, h * 0.14f, w - strokePx, h * 0.86f, strokePaint)
        } else {
            canvas.drawRoundRect(rect, radiusPx, radiusPx, glowPaint)
            canvas.drawRoundRect(rect, radiusPx, radiusPx, strokePaint)
        }

        postInvalidateOnAnimation()
    }
}
