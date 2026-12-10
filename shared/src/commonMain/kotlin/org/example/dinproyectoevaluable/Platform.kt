package org.example.dinproyectoevaluable

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
