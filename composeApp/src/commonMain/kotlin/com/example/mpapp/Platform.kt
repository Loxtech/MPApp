package com.example.mpapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun exitApp()
