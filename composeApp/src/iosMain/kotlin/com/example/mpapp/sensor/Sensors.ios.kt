package com.example.mpapp.sensor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

actual class ShakeDetector {
    private val motionManager = CMMotionManager()
    private var onShake: (() -> Unit)? = null
    private val shakeThreshold = 2.0

    @OptIn(ExperimentalForeignApi::class)
    actual fun startListening(onShake: () -> Unit) {
        this.onShake = onShake
        if (motionManager.isAccelerometerAvailable()) {
            motionManager.accelerometerUpdateInterval = 0.1
            motionManager.startAccelerometerUpdatesToQueue(NSOperationQueue.mainQueue()) { data, error ->
                data?.acceleration?.let { acceleration ->
                    acceleration.useContents {
                        if (kotlin.math.abs(x) > shakeThreshold ||
                            kotlin.math.abs(y) > shakeThreshold ||
                            kotlin.math.abs(z) > shakeThreshold
                        ) {
                            this@ShakeDetector.onShake?.invoke()
                        }
                    }
                }
            }
        }
    }

    actual fun stopListening() {
        motionManager.stopAccelerometerUpdates()
        onShake = null
    }
}

@Composable
actual fun rememberShakeDetector(onShake: () -> Unit): ShakeDetector {
    val shakeDetector = remember { ShakeDetector() }

    DisposableEffect(onShake) {
        shakeDetector.startListening(onShake)
        onDispose {
            shakeDetector.stopListening()
        }
    }

    return shakeDetector
}
