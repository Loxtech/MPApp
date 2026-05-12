package com.example.mpapp.sensor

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

// Implementering af ShakeDetector til Android.
// Bruger SensorEventListener til at lytte på accelerometer-data.
actual class ShakeDetector(private val context: Context) : SensorEventListener {
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var onShake: (() -> Unit)? = null

    private var lastAcceleration = 0f
    private var currentAcceleration = 0f
    private var shakeThreshold = 10f // Grænseværdi for hvornår en rysten detekteres

    actual fun startListening(onShake: () -> Unit) {
        Log.d("ShakeDetector", "Starting listener")
        this.onShake = onShake
        
        // Henter systemets sensor manager og accelerometeret
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        if (accelerometer == null) {
            Log.e("ShakeDetector", "No accelerometer found")
        }

        // Registrerer listeneren med en forsinkelse der passer til UI-opdateringer
        val registered = sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI) ?: false
        Log.d("ShakeDetector", "Listener registered: $registered")
        
        // Initialiserer accelerationsværdier med jordens tyngdekraft
        lastAcceleration = SensorManager.GRAVITY_EARTH
        currentAcceleration = SensorManager.GRAVITY_EARTH
    }

    actual fun stopListening() {
        Log.d("ShakeDetector", "Stopping listener")
        sensorManager?.unregisterListener(this)
        onShake = null
    }

    // Kaldes hver gang sensoren måler en ny værdi
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Beregner den samlede acceleration (vektorens længde)
            lastAcceleration = currentAcceleration
            currentAcceleration = sqrt(x * x + y * y + z * z)
            
            // Finder forskellen i acceleration (delta)
            val delta = kotlin.math.abs(currentAcceleration - lastAcceleration)

            // Hvis rysten er kraftig nok, udløses onShake callbacket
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

    // Håndterer sensorens livscyklus i forhold til Compose
    DisposableEffect(onShake) {
        shakeDetector.startListening(onShake)
        onDispose {
            // Sørger for at stoppe sensoren når skærmen fjernes for at spare strøm
            shakeDetector.stopListening()
        }
    }

    return shakeDetector
}
