package com.example.labpdm.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

// Calls onShake when the phone is shaken. Uses the accelerometer, and only listens while the
// screen is visible, so it does not drain the battery in the background.
@Composable
fun ShakeEffect(onShake: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnShake by rememberUpdatedState(onShake)

    DisposableEffect(lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShake = 0L
        var listening = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // how many times stronger than gravity the phone is being pushed (1 = at rest)
                val force = sqrt(
                    event.values[0] * event.values[0] +
                            event.values[1] * event.values[1] +
                            event.values[2] * event.values[2]
                ) / SensorManager.GRAVITY_EARTH
                val now = SystemClock.elapsedRealtime()
                // one shake can give many readings, so wait before counting another one
                if (force > SHAKE_FORCE && now - lastShake > SHAKE_PAUSE_MS) {
                    lastShake = now
                    currentOnShake()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        fun start() {
            if (!listening && accelerometer != null) {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
                listening = true
            }
        }

        fun stop() {
            if (listening) {
                sensorManager.unregisterListener(listener)
                listening = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> start()
                Lifecycle.Event.ON_PAUSE -> stop()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stop()
        }
    }
}

private const val SHAKE_FORCE = 2.5f
private const val SHAKE_PAUSE_MS = 1500L
