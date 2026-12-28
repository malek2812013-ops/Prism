package com.example.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * Normalized phone tilt coordinates in [-1f, 1f].
 * tiltX > 0 when leaning right; tiltY > 0 when leaning forward/down.
 */
data class TiltState(
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val hasHardwareSensor: Boolean = false,
)

class TiltSensorManager(private val context: Context) {

    fun observeTilt(): Flow<TiltState> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || gravitySensor == null) {
            trySend(TiltState(0f, 0f, hasHardwareSensor = false))
            awaitClose { }
            return@callbackFlow
        }

        val displayManager = context.getSystemService(DisplayManager::class.java)
        var filteredX = 0f
        var filteredY = 0f
        val alpha = 0.16f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rawX = event.values.getOrNull(0) ?: 0f
                val rawY = event.values.getOrNull(1) ?: 0f

                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0

                val (mappedX, mappedY) = when (rotation) {
                    Surface.ROTATION_90 -> Pair(-rawY, rawX)
                    Surface.ROTATION_180 -> Pair(-rawX, -rawY)
                    Surface.ROTATION_270 -> Pair(rawY, -rawX)
                    else -> Pair(rawX, rawY)
                }

                // Divide by ~6.5 m/s^2 so a natural ~40° lean maps smoothly to [-1, 1]
                val normX = (-mappedX / 6.5f).coerceIn(-1f, 1f)
                val normY = ((mappedY - 4.8f) / 6.5f).coerceIn(-1f, 1f)

                filteredX += alpha * (normX - filteredX)
                filteredY += alpha * (normY - filteredY)

                trySend(TiltState(filteredX, filteredY, hasHardwareSensor = true))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, gravitySensor, SensorManager.SENSOR_DELAY_GAME)
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.conflate()
}
