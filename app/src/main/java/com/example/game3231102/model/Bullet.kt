package com.example.game3231102.model

data class Bullet(
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = 5f,
    val height: Float = 15f,
    val speed: Float = 10f,
    val isActive: Boolean = true
)
