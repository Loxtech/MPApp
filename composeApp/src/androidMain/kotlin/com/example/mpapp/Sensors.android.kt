package com.example.mpapp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

actual class ShakeDetector(private val context: Context) : SensorEventListener {
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var onShake: (() -> Unit)? = null

    private var lastAcceleration = 0f
    private var currentAcceleration = 0f
    private var shakeThreshold = 10f

    actual fun startListening(onShake: () -> Unit) {
        Log.d("ShakeDetector", "Starting listener")
        this.onShake = onShake
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        if (accelerometer == null) {
            Log.e("ShakeDetector", "No accelerometer found")
        }

        val registered = sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI) ?: false
        Log.d("ShakeDetector", "Listener registered: $registered")
        
        lastAcceleration = SensorManager.GRAVITY_EARTH
        currentAcceleration = SensorManager.GRAVITY_EARTH
    }

    actual fun stopListening() {
        Log.d("ShakeDetector", "Stopping listener")
        sensorManager?.unregisterListener(this)
        onShake = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            lastAcceleration = currentAcceleration
            currentAcceleration = sqrt(x * x + y * y + z * z)
            val delta = kotlin.math.abs(currentAcceleration - lastAcceleration)

            if (delta > shakeThreshold) {
                Log.d("ShakeDetector", "Shake detected! Delta: $delta")
                onShake?.invoke()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
actual fun rememberShakeDetector(onShake: () -> Unit): ShakeDetector {
    val context = LocalContext.current
    val shakeDetector = remember { ShakeDetector(context) }

    DisposableEffect(onShake) {
        shakeDetector.startListening(onShake)
        onDispose {
            shakeDetector.stopListening()
        }
    }

    return shakeDetector
}
