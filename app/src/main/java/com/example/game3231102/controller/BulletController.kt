package com.example.game3231102.controller

import com.example.game3231102.model.Bullet

class BulletController {

    // Crear un nuevo proyectil
    fun createBullet(
        x: Float,
        y: Float
    ): Bullet {

        return Bullet(
            x = x,
            y = y
        )
    }

    // Actualizar la posición de un proyectil
    fun updateBullet(
        bullet: Bullet
    ): Bullet {

        if (!bullet.isActive) {
            return bullet
        }

        return bullet.copy(
            y = bullet.y - bullet.speed
        )
    }

    // Actualizar todos los proyectiles
    fun updateBullets(
        bullets: List<Bullet>
    ): List<Bullet> {

        return bullets.map { bullet ->
            updateBullet(bullet)
        }
    }
}