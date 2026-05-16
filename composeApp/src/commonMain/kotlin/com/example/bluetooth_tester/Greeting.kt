package com.example.bluetooth_tester

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return "Hello from ${platform.name}! HEYYYYY"
    }
}