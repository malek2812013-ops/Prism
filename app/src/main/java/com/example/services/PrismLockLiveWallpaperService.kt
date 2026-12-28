package com.example.services

import android.app.KeyguardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.R
import com.example.data.LauncherDatabase
import com.example.data.LauncherPreferences
import com.example.graphics.DepthMaskProcessor
import com.example.graphics.WallpaperSceneAnalysis
import com.example.graphics.WallpaperSceneAnalyzer
import com.example.graphics.drawHandwrittenTextOnNativeCanvas
import com.example.models.ClockFontChoice
import com.example.models.GlyphSerializer
import com.example.models.GlyphStroke
import com.example.models.LiveEffectType
import com.example.models.LockScreenConfig
import com.example.models.WallpaperPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * REAL Android Live Wallpaper Service that actually draws:
 * 1) The chosen/custom wallpaper with subtle gyroscope parallax
 * 2) Live animated atmospheric FX (Aurora / Starlight / Prisms / Glass Rain)
 * 3) The ticking 3D extruded clock with user's custom font OR hand-drawn vector glyphs
 * 4) The foreground subject cutout layered ON TOP of the clock so it hides naturally behind it
 *
 * When `lockOnlyClock` is enabled (default), the clock, date, message, vignette, and cutout
 * overlay are drawn ONLY while the device is locked (KeyguardManager.isKeyguardLocked),
 * keeping Honor's Home screen and Recents screen completely clean.
 */
class PrismLockLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = PrismDepthEngine()

    private inner class PrismDepthEngine : Engine(), SensorEventListener {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val handler = Handler(Looper.getMainLooper())
        private val prefs by lazy { LauncherPreferences(applicationContext) }
        private val db by lazy { LauncherDatabase.getInstance(applicationContext) }
        private val keyguardManager by lazy {
            getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        }

        private var config: LockScreenConfig = LockScreenConfig()
        private var glyphs: Map<Char, List<GlyphStroke>> = emptyMap()
        private var baseBitmap: Bitmap? = null
        private var fgBitmap: Bitmap? = null
        private var sceneAnalysis: WallpaperSceneAnalysis = WallpaperSceneAnalysis()

        private var lastLoadedKey: String = ""
        private var lastMaskKey: String = ""
        private var lastAnalyzedKey: String = ""

        private var sensorManager: SensorManager? = null
        private var accelerometer: Sensor? = null
        private var tiltX = 0f
        private var tiltY = 0f
        private var visible = false
        private var startTimeMs = System.currentTimeMillis()

        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    val delayMs = if (config.liveEffect == LiveEffectType.NONE && config.clock3DIntensity < 0.05f) 1000L else 33L
                    handler.postDelayed(this, delayMs)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            scope.launch {
                prefs.lockScreenConfig.collectLatest { cfg ->
                    config = cfg
                    ensureBitmapsLoaded(cfg)
                    drawFrame()
                }
            }
            scope.launch {
                db.glyphDao().observeAll()
                    .map { list ->
                        list.mapNotNull { e ->
                            val ch = e.charKey.firstOrNull() ?: return@mapNotNull null
                            ch to GlyphSerializer.decode(e.strokesJson)
                        }.toMap()
                    }
                    .collectLatest { map ->
                        glyphs = map
                        drawFrame()
                    }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                startTimeMs = System.currentTimeMillis()
                accelerometer?.let {
                    sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                }
                handler.removeCallbacks(drawRunnable)
                handler.post(drawRunnable)
            } else {
                sensorManager?.unregisterListener(this)
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            visible = false
            handler.removeCallbacks(drawRunnable)
            sensorManager?.unregisterListener(this)
        }

        override fun onDestroy() {
            super.onDestroy()
            handler.removeCallbacks(drawRunnable)
            sensorManager?.unregisterListener(this)
            scope.cancel()
        }

        override fun onSensorChanged(event: SensorEvent?) {
            event ?: return
            val targetX = (event.values[0] / 7.5f).coerceIn(-1f, 1f)
            val targetY = ((event.values[1] - 4.5f) / 7.5f).coerceIn(-1f, 1f)
            tiltX = tiltX * 0.85f + (-targetX) * 0.15f
            tiltY = tiltY * 0.85f + targetY * 0.15f
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private fun ensureBitmapsLoaded(cfg: LockScreenConfig) {
            val resId = when (cfg.wallpaperPreset) {
                WallpaperPreset.PRISM_PEAK -> R.drawable.img_wallpaper_prism
                WallpaperPreset.MONSTERA_CRYSTAL -> R.drawable.img_wallpaper_botanical
                WallpaperPreset.NEBULA_ASTRONAUT -> R.drawable.img_wallpaper_astronaut
                WallpaperPreset.CUSTOM_PHOTO -> null
            }
            val loadKey = "${cfg.wallpaperPreset.name}|${cfg.customWallpaperUri.orEmpty()}"
            val maskKey = "$loadKey|${cfg.depthEnabled}|${cfg.depthThreshold}|${cfg.subjectCutoutStartRatio}|${cfg.maskFeather}"
            val analyzeKey = "$maskKey|${cfg.smartAdaptEnabled}"

            scope.launch(Dispatchers.IO) {
                if (loadKey != lastLoadedKey || baseBitmap == null) {
                    val decoded = DepthMaskProcessor.decodeSampledWallpaper(
                        context = applicationContext,
                        drawableResId = resId,
                        customUri = if (cfg.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) cfg.customWallpaperUri else null,
                        maxDimen = 1280
                    )
                    baseBitmap = decoded
                    lastLoadedKey = loadKey
                    lastMaskKey = ""
                    lastAnalyzedKey = ""
                }
                val src = baseBitmap
                if (src != null && maskKey != lastMaskKey) {
                    fgBitmap = if (cfg.depthEnabled) {
                        DepthMaskProcessor.buildForegroundCutout(
                            source = src,
                            threshold = cfg.depthThreshold,
                            subjectTopRatio = cfg.subjectCutoutStartRatio,
                            feather = cfg.maskFeather
                        )
                    } else null
                    lastMaskKey = maskKey
                    lastAnalyzedKey = ""
                }
                if (src != null && cfg.smartAdaptEnabled && analyzeKey != lastAnalyzedKey) {
                    sceneAnalysis = WallpaperSceneAnalyzer.analyze(src, fgBitmap)
                    lastAnalyzedKey = analyzeKey
                }
            }
        }

        private fun resolveTypeface(font: ClockFontChoice): Typeface {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val resId = when (font) {
                    ClockFontChoice.OUTFIT -> R.font.outfit
                    ClockFontChoice.SPACE_GROTESK -> R.font.space_grotesk
                    ClockFontChoice.PLAYFAIR -> R.font.playfair_display
                    ClockFontChoice.JETBRAINS -> R.font.jetbrains_mono
                    ClockFontChoice.PACIFICO -> R.font.pacifico
                    ClockFontChoice.BEBAS_NEUE -> R.font.bebas_neue
                    ClockFontChoice.SYNE -> R.font.syne
                    ClockFontChoice.RIGHTEOUS -> R.font.righteous
                    ClockFontChoice.CAVEAT -> R.font.caveat
                    ClockFontChoice.CORMORANT -> R.font.cormorant_garamond
                    ClockFontChoice.ORBITRON -> R.font.orbitron
                    ClockFontChoice.HANDWRITING -> null
                }
                if (resId != null) {
                    runCatching { resources.getFont(resId) }.getOrNull()?.let { return it }
                }
            }
            return when (font) {
                ClockFontChoice.PLAYFAIR, ClockFontChoice.CORMORANT -> Typeface.SERIF
                ClockFontChoice.JETBRAINS, ClockFontChoice.ORBITRON -> Typeface.MONOSPACE
                ClockFontChoice.PACIFICO, ClockFontChoice.CAVEAT -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                else -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val w = canvas.width.toFloat()
                val h = canvas.height.toFloat()
                if (w <= 0f || h <= 0f) return

                canvas.drawColor(Color.parseColor("#060A14"))

                val cfg = config
                val isLocked = keyguardManager?.isKeyguardLocked == true
                val shouldDrawLockClock = !cfg.lockOnlyClock || isLocked

                val parallaxX = -tiltX * w * 0.022f * cfg.clock3DIntensity
                val parallaxY = -tiltY * h * 0.015f * cfg.clock3DIntensity

                // LAYER 1: Base wallpaper
                baseBitmap?.let { bmp ->
                    drawCenterCrop(canvas, bmp, w, h, 1.07f, parallaxX * 0.45f, parallaxY * 0.45f)
                }

                // LAYER 2: Live Atmospheric FX
                val phase = ((System.currentTimeMillis() - startTimeMs) % 9000L) / 9000f
                drawLiveFx(canvas, cfg.liveEffect, w, h, phase)

                // Keep Honor's Home Screen & Recents completely clean when unlocked!
                if (!shouldDrawLockClock) return

                val smart = cfg.smartAdaptEnabled
                val analysis = sceneAnalysis

                // Soft top vignette for clock readability (skip if sky is already light in smart mode)
                if (!(smart && analysis.isLightSky)) {
                    val vigPaint = Paint().apply {
                        shader = LinearGradient(
                            0f, 0f, 0f, h * 0.45f,
                            Color.argb(110, 0, 0, 0),
                            Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, w, h * 0.45f, vigPaint)
                }

                // LAYER 3: Ticking 3D Extruded Clock (with real handwritten vector glyph support!)
                val now = Date()
                val timePattern = if (cfg.use24Hour) "HH:mm" else "hh:mm"
                val timeStr = SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
                val dateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now).uppercase(Locale.getDefault())

                val clockCenterX = w * cfg.clockHorizontalBias.coerceIn(0.15f, 0.85f) + parallaxX * 0.85f
                val targetBiasY = if (smart) analysis.suggestedBiasY else cfg.clockVerticalBias
                val clockCenterY = h * targetBiasY.coerceIn(0.10f, 0.72f) + parallaxY * 0.85f
                val clockSizePx = (w * 0.24f * cfg.clockScale.coerceIn(0.65f, 1.85f))
                val clockColor = if (smart) analysis.inkHex.toInt() else cfg.clockColorHex.toInt()
                val accentColor = if (smart) analysis.accentHex.toInt() else clockColor
                val useHandwriting = cfg.clockFont == ClockFontChoice.HANDWRITING && glyphs.isNotEmpty()
                val typeface = resolveTypeface(cfg.clockFont)

                canvas.save()
                canvas.rotate(cfg.clockRotationDeg, clockCenterX, clockCenterY)

                if (cfg.showDate) {
                    val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(220, Color.red(clockColor), Color.green(clockColor), Color.blue(clockColor))
                        textSize = (clockSizePx * 0.16f).coerceAtLeast(24f)
                        letterSpacing = 0.14f
                        this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(dateStr, clockCenterX, clockCenterY - clockSizePx * 0.62f, datePaint)
                }

                val depthLayers = (5 * cfg.clock3DIntensity.coerceAtLeast(0.2f)).roundToInt().coerceIn(1, 7)
                val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = clockSizePx
                    this.typeface = typeface
                    textAlign = Paint.Align.CENTER
                    letterSpacing = -0.04f
                }

                for (i in depthLayers downTo 1) {
                    val offX = i * (3.2f + tiltX * 2.4f)
                    val offY = i * (3.8f + tiltY * 2.0f)
                    if (useHandwriting) {
                        drawHandwrittenTextOnNativeCanvas(
                            canvas = canvas,
                            text = timeStr,
                            glyphs = glyphs,
                            centerX = clockCenterX + offX,
                            centerY = clockCenterY + offY,
                            charHeightPx = clockSizePx * 0.90f,
                            colorInt = Color.argb(65, 0, 0, 0)
                        )
                    } else {
                        clockPaint.color = Color.argb(68, 0, 0, 0)
                        canvas.drawText(timeStr, clockCenterX + offX, clockCenterY + clockSizePx * 0.32f + offY, clockPaint)
                    }
                }

                if (useHandwriting) {
                    drawHandwrittenTextOnNativeCanvas(
                        canvas = canvas,
                        text = timeStr,
                        glyphs = glyphs,
                        centerX = clockCenterX,
                        centerY = clockCenterY,
                        charHeightPx = clockSizePx * 0.90f,
                        colorInt = clockColor
                    )
                } else {
                    clockPaint.shader = LinearGradient(
                        clockCenterX, clockCenterY - clockSizePx * 0.5f,
                        clockCenterX, clockCenterY + clockSizePx * 0.5f,
                        clockColor,
                        if (smart) Color.argb(230, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                        else Color.argb(200, Color.red(clockColor), Color.green(clockColor), Color.blue(clockColor)),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawText(timeStr, clockCenterX, clockCenterY + clockSizePx * 0.32f, clockPaint)
                    clockPaint.shader = null
                }

                if (cfg.clockMessage.isNotBlank()) {
                    val msgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(215, Color.red(clockColor), Color.green(clockColor), Color.blue(clockColor))
                        textSize = (clockSizePx * 0.17f).coerceAtLeast(24f)
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(cfg.clockMessage, clockCenterX, clockCenterY + clockSizePx * 0.62f, msgPaint)
                }
                canvas.restore()

                // LAYER 4: Foreground Subject Cutout (ON TOP of the ticking clock!)
                if (cfg.depthEnabled) {
                    fgBitmap?.let { fg ->
                        val fgOffX = parallaxX * 1.35f + cfg.foregroundOffsetX * w * 0.25f
                        val fgOffY = parallaxY * 1.35f + cfg.foregroundOffsetY * h * 0.25f
                        drawCenterCrop(canvas, fg, w, h, 1.07f * cfg.foregroundScale.coerceIn(0.8f, 1.35f), fgOffX, fgOffY)
                    }
                }
            } catch (_: Throwable) {
                // Surface might be tearing down during screen off/unlock transitions
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }
        }

        private fun drawCenterCrop(
            canvas: Canvas,
            bitmap: Bitmap,
            viewW: Float,
            viewH: Float,
            scaleMult: Float,
            tx: Float,
            ty: Float,
        ) {
            val scale = max(viewW / bitmap.width, viewH / bitmap.height) * scaleMult
            val dw = bitmap.width * scale
            val dh = bitmap.height * scale
            val left = (viewW - dw) / 2f + tx
            val top = (viewH - dh) / 2f + ty
            canvas.drawBitmap(bitmap, null, RectF(left, top, left + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
        }

        private fun drawLiveFx(canvas: Canvas, effect: LiveEffectType, w: Float, h: Float, phase: Float) {
            if (effect == LiveEffectType.NONE) return
            val rad = phase * 2f * PI.toFloat()
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            when (effect) {
                LiveEffectType.AURORA_DRIFT -> {
                    val x1 = w * (0.3f + 0.25f * sin(rad))
                    val y1 = h * (0.22f + 0.08f * cos(rad))
                    paint.shader = RadialGradient(x1, y1, w * 0.65f, Color.argb(90, 56, 189, 248), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                    canvas.drawCircle(x1, y1, w * 0.65f, paint)
                    val x2 = w * (0.72f + 0.20f * cos(rad))
                    val y2 = h * (0.38f + 0.09f * sin(rad))
                    paint.shader = RadialGradient(x2, y2, w * 0.55f, Color.argb(75, 129, 140, 248), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                    canvas.drawCircle(x2, y2, w * 0.55f, paint)
                }
                LiveEffectType.STARLIGHT -> {
                    paint.shader = null
                    for (i in 0 until 28) {
                        val sx = ((i * 73) % 100) / 100f * w
                        val sy = (((i * 41) % 100) / 100f + phase * 0.15f) % 1f * h
                        val tw = (0.35f + 0.65f * sin(rad * 2f + i).coerceAtLeast(0f))
                        paint.color = Color.argb((tw * 180).toInt(), 255, 255, 255)
                        canvas.drawCircle(sx, sy, 4f + (i % 3) * 2.5f, paint)
                    }
                }
                LiveEffectType.FLOATING_PRISMS -> {
                    paint.shader = null
                    for (i in 0 until 10) {
                        val px = ((i * 89) % 100) / 100f * w + sin(rad + i) * 32f
                        val py = (((i * 53) % 100) / 100f + (1f - phase) * 0.25f) % 1f * h
                        paint.color = if (i % 2 == 0) Color.argb(55, 56, 189, 248) else Color.argb(55, 232, 121, 249)
                        canvas.drawCircle(px, py, 28f + (i % 4) * 18f, paint)
                    }
                }
                LiveEffectType.RAIN_GLASS -> {
                    paint.shader = null
                    paint.color = Color.argb(75, 255, 255, 255)
                    paint.strokeWidth = 3f
                    for (i in 0 until 28) {
                        val rx = ((i * 37) % 100) / 100f * w
                        val ry = (((i * 29) % 100) / 100f + phase * (1.2f + (i % 3) * 0.3f)) % 1f * h
                        canvas.drawLine(rx, ry, rx - 8f, ry + 56f, paint)
                    }
                }
                LiveEffectType.NONE -> Unit
            }
        }
    }
}
