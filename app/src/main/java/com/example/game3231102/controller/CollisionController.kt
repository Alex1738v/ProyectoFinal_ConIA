
package com.example.game3231102.controller

import com.example.game3231102.model.Player
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.Bullet

class CollisionController {

    // Verificar colisión entre dos rectángulos
    private fun checkCollision(
        x1: Float,
        y1: Float,
        width1: Float,
        height1: Float,
        x2: Float,
        y2: Float,
        width2: Float,
        height2: Float
    ): Boolean {

        return x1 < x2 + width2 &&
                x1 + width1 > x2 &&
                y1 < y2 + height2 &&
                y1 + height1 > y2
    }

    // Detectar colisión entre proyectil y enemigo
    fun checkBulletEnemyCollision(
        bullet: Bullet,
        enemy: Enemy
    ): Boolean {

        if (!bullet.isActive) return false

        return checkCollision(
            bullet.x,
            bullet.y,
            bullet.width,
            bullet.height,
            enemy.x,
            enemy.y,
            enemy.width,
            enemy.height
        )
    }

    // Detectar colisión entre nave y enemigo
    fun checkPlayerEnemyCollision(
        player: Player,
        enemy: Enemy
    ): Boolean {

        return checkCollision(
            player.x,
            player.y,
            60f,
            50f,
            enemy.x,
            enemy.y,
            enemy.width,
            enemy.height
        )
    }
}
