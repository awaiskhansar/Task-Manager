package com.example.shared

class JvmPlatform : Platform {
    override val name: String = "JVM " + System.getProperty("java.version")
    override val isMobile: Boolean = false
}

actual fun getPlatform(): Platform = JvmPlatform()
