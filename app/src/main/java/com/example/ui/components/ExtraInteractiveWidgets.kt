package com.example.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.models.InteractiveWidgetsConfig
import com.example.sensors.TiltState
import com.example.ui.theme.LocalMoodTheme
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive Battery Liquid Orb widget — reads REAL device battery level & charging state
 * and sloshes fluid dynamically as you tilt your Honor phone!
 */
@Composable
fun BatteryOrbWidget(
    config: InteractiveWidgetsConfig,
    tilt: TiltState,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    var level by remember { mutableIntStateOf(78) }
    var isCharging by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                intent ?: return
                val lvl = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                if (lvl >= 0) level = (lvl * 100 / scale).coerceIn(0, 100)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val initial = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        initial?.let { receiver.onReceive(context, it) }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val infinite = rememberInfiniteTransition(label = "liquidWave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "wave"
    )
    val smoothTilt by animateFloatAsState(
        targetValue = tilt.tiltX.coerceIn(-1f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.55f),
        label = "orbTilt"
    )
    val orbColor = Color(config.batteryOrbColorHex)

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(68.dp)) {
                val r = size.minDimension / 2f
                val circle = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                }
                drawCircle(color = orbColor.copy(alpha = 0.14f), radius = r)
                clipPath(circle) {
                    val baseY = size.height * (1f - (level / 100f).coerceIn(0.08f, 0.96f))
                    val tiltDrop = smoothTilt * 16.dp.toPx()
                    val wave = Path().apply {
                        moveTo(0f, size.height)
                        for (x in 0..24) {
                            val fx = x / 24f
                            val px = fx * size.width
                            val slope = (fx - 0.5f) * 2f * tiltDrop
                            val ripple = sin((fx * 2f + wavePhase * 2f) * PI).toFloat() * 3.5.dp.toPx()
                            lineTo(px, baseY + slope + ripple)
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(wave, color = orbColor.copy(alpha = 0.82f))
                }
                drawCircle(
                    color = orbColor.copy(alpha = 0.55f),
                    radius = r - 1.5.dp.toPx(),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
            if (isCharging) {
                Icon(Icons.Default.Bolt, contentDescription = "Charging", tint = Color.White, modifier = Modifier.size(22.dp))
            } else {
                Text("$level%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = mood.onSurface)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isCharging) "Charging · $level%" else "Battery Fluid",
                style = MaterialTheme.typography.titleMedium,
                color = mood.onSurface
            )
            Text(
                text = if (tilt.hasHardwareSensor) "Tilt phone to slosh liquid" else "Live system battery readout",
                style = MaterialTheme.typography.bodySmall,
                color = mood.onSurfaceMuted
            )
        }
    }
}

/**
 * Interactive Focus / Pomodoro Timer Ring widget — tap Play/Pause/Reset right on Home!
 */
@Composable
fun FocusTimerWidget(
    config: InteractiveWidgetsConfig,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mood = LocalMoodTheme.current
    val totalSec = (config.focusMinutes.coerceIn(1, 90)) * 60
    var remainingSec by remember(totalSec) { mutableIntStateOf(totalSec) }
    var running by remember { mutableStateOf(false) }
    val accent = Color(config.focusColorHex)

    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            if (remainingSec == 0) {
                running = false
                vibrateBrief(context)
            }
        }
    }

    val progress = if (totalSec > 0) remainingSec.toFloat() / totalSec.toFloat() else 0f
    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(62.dp)) {
                val stroke = 5.dp.toPx()
                drawArc(
                    color = accent.copy(alpha = 0.2f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Text(formatted, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = mood.onSurface)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("Focus Timer", style = MaterialTheme.typography.titleMedium, color = mood.onSurface)
            Text(if (running) "Running..." else "${config.focusMinutes} min session", style = MaterialTheme.typography.bodySmall, color = mood.onSurfaceMuted)
        }
        Surface(shape = CircleShape, color = accent.copy(alpha = 0.2f)) {
            IconButton(onClick = {
                if (remainingSec == 0) remainingSec = totalSec
                running = !running
            }) {
                Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Start or pause", tint = accent)
            }
        }
        IconButton(onClick = { running = false; remainingSec = totalSec }) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset timer", tint = mood.onSurfaceMuted)
        }
    }
}

/**
 * Interactive Daily Habit Counter widget — tap + / - right on Home, persisted in DataStore!
 */
@Composable
fun HabitCounterWidget(
    config: InteractiveWidgetsConfig,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mood = LocalMoodTheme.current
    val accent = Color(config.habitColorHex)
    val ratio = (config.habitCount.toFloat() / config.habitTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animRatio by animateFloatAsState(targetValue = ratio, label = "habitArc")

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .clickable(onClick = onIncrement),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(58.dp)) {
                val stroke = 5.dp.toPx()
                drawArc(
                    color = accent.copy(alpha = 0.18f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * animRatio,
                    useCenter = false,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Text("${config.habitCount}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = mood.onSurface)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(config.habitLabel.ifBlank { "Daily Habit" }, style = MaterialTheme.typography.titleMedium, color = mood.onSurface, maxLines = 1)
            Text(
                text = if (config.habitCount >= config.habitTarget) "Goal reached!" else "${config.habitCount} / ${config.habitTarget}",
                style = MaterialTheme.typography.bodySmall,
                color = if (config.habitCount >= config.habitTarget) accent else mood.onSurfaceMuted
            )
        }
        IconButton(onClick = onDecrement) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = mood.onSurfaceMuted)
        }
        Surface(shape = CircleShape, color = accent) {
            IconButton(onClick = onIncrement) {
                Icon(Icons.Default.Add, contentDescription = "Increase", tint = if (mood.isDark) Color(0xFF06101D) else Color.White)
            }
        }
        IconButton(onClick = onReset) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset counter", tint = mood.onSurfaceMuted, modifier = Modifier.size(18.dp))
        }
    }
}

private fun vibrateBrief(context: Context) {
    runCatching {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib?.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vib?.vibrate(180)
        }
    }
}
