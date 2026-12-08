package com.example.game3231102.controller

import com.example.game3231102.model.Enemy

class EnemyController {
    fun moveEnemy(enemy: Enemy, speed: Float): Enemy {
        return enemy.copy(y = enemy.y + speed)
    }
}