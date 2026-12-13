package com.example.game3231102.controller

import com.example.game3231102.model.Bullet

class BulletController {

    // Crear un nuevo proyectil
    fun createBullet(
        x: Float,
        y: Float,
        speed: Float = 10f
    ): Bullet {

        return Bullet(
            x = x,
            y = y,
            speed = speed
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

    // Actualizar todos los proyectiles y eliminar los que salen del escenario
    fun updateBullets(
        bullets: List<Bullet>,
        canvasHeight: Float
    ): List<Bullet> {

        return bullets
            .map { bullet ->
                updateBullet(bullet)
            }
            .filter { bullet ->
                bullet.isActive &&
                        bullet.y + bullet.height > 0f &&
                        bullet.y < canvasHeight
            }
    }
}