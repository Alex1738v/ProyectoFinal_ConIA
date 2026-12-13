
package com.example.game3231102.game

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameManagerCollisionTest {

    // PRUEBA 1: Detectar impacto entre proyectil y enemigo
    @Test
    fun detectBulletEnemyCollisions_detectsCollision() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f)
                )
            )
        )

        val collisions = manager.detectBulletEnemyCollisions()

        assertEquals(1, collisions.size)
    }

    // PRUEBA 2: No detectar impacto cuando están separados
    @Test
    fun detectBulletEnemyCollisions_doesNotDetectSeparatedObjects() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 10f, y = 10f)
                ),
                enemies = listOf(
                    Enemy(x = 200f, y = 200f)
                )
            )
        )

        val collisions = manager.detectBulletEnemyCollisions()

        assertTrue(collisions.isEmpty())
    }

    // PRUEBA 3: Ignorar proyectiles inactivos
    @Test
    fun detectBulletEnemyCollisions_ignoresInactiveBullets() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f, isActive = false)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f)
                )
            )
        )

        val collisions = manager.detectBulletEnemyCollisions()

        assertTrue(collisions.isEmpty())
    }

    // PRUEBA 4: Detectar múltiples impactos
    @Test
    fun detectBulletEnemyCollisions_detectsMultipleCollisions() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f),
                    Bullet(x = 200f, y = 200f)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f),
                    Enemy(x = 200f, y = 200f)
                )
            )
        )

        val collisions = manager.detectBulletEnemyCollisions()

        assertEquals(2, collisions.size)
    }
}
