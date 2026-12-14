
package com.example.game3231102.game

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Test

class GameManagerEnemyDestructionTest {

    // PRUEBA 1: Eliminar enemigo impactado
    @Test
    fun destroyHitEnemies_removesImpactedEnemy() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(Bullet(x = 100f, y = 100f)),
                enemies = listOf(Enemy(x = 100f, y = 100f))
            )
        )

        val destroyed = manager.destroyHitEnemies()

        assertEquals(1, destroyed)
        assertEquals(0, manager.gameState.enemies.size)
    }

    // PRUEBA 2: Conservar enemigos no impactados
    @Test
    fun destroyHitEnemies_keepsUnimpactedEnemies() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(Bullet(x = 100f, y = 100f)),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f),
                    Enemy(x = 300f, y = 300f)
                )
            )
        )

        manager.destroyHitEnemies()

        assertEquals(1, manager.gameState.enemies.size)
        assertEquals(300f, manager.gameState.enemies[0].x)
    }

    // PRUEBA 3: No eliminar enemigos cuando no hay impactos
    @Test
    fun destroyHitEnemies_keepsAllEnemiesWithoutCollisions() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(Bullet(x = 10f, y = 10f)),
                enemies = listOf(
                    Enemy(x = 200f, y = 200f),
                    Enemy(x = 300f, y = 300f)
                )
            )
        )

        val destroyed = manager.destroyHitEnemies()

        assertEquals(0, destroyed)
        assertEquals(2, manager.gameState.enemies.size)
    }

    // PRUEBA 4: Eliminar varios enemigos impactados
    @Test
    fun destroyHitEnemies_removesMultipleImpactedEnemies() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f),
                    Bullet(x = 200f, y = 200f)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f),
                    Enemy(x = 200f, y = 200f),
                    Enemy(x = 400f, y = 400f)
                )
            )
        )

        val destroyed = manager.destroyHitEnemies()

        assertEquals(2, destroyed)
        assertEquals(1, manager.gameState.enemies.size)
        assertEquals(400f, manager.gameState.enemies[0].x)
    }

}
