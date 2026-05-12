package com.example.bluetooth_tester

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform