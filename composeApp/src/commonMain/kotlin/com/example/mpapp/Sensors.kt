package com.example.mpapp

import androidx.compose.runtime.Composable

expect class ShakeDetector {
    fun startListening(onShake: () -> Unit)
    fun stopListening()
}

@Composable
expect fun rememberShakeDetector(onShake: () -> Unit): ShakeDetector
