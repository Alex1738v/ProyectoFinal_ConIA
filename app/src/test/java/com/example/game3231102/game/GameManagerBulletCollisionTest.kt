
package com.example.game3231102.game

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Test

class GameManagerBulletCollisionTest {

    @Test
    fun destroyHitEnemies_removesImpactedBullet() {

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

        manager.destroyHitEnemies()

        assertEquals(0, manager.gameState.bullets.size)
        assertEquals(0, manager.gameState.enemies.size)
    }

    @Test
    fun destroyHitEnemies_preservesUnimpactedBullets() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f),
                    Bullet(x = 300f, y = 300f)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f)
                )
            )
        )

        manager.destroyHitEnemies()

        assertEquals(1, manager.gameState.bullets.size)
        assertEquals(300f, manager.gameState.bullets[0].x)
    }

    @Test
    fun destroyHitEnemies_oneBulletDestroysOnlyOneEnemy() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f)
                ),
                enemies = listOf(
                    Enemy(x = 100f, y = 100f),
                    Enemy(x = 110f, y = 110f)
                )
            )
        )

        manager.destroyHitEnemies()

        assertEquals(0, manager.gameState.bullets.size)
        assertEquals(1, manager.gameState.enemies.size)
    }


    @Test
    fun destroyHitEnemies_handlesMultipleCollisionsAndPreservesUnimpactedElements() {

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(
                    Bullet(x = 100f, y = 100f),
                    Bullet(x = 200f, y = 200f),
                    Bullet(x = 500f, y = 500f)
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
        assertEquals(1, manager.gameState.bullets.size)
        assertEquals(500f, manager.gameState.bullets[0].x)

        assertEquals(1, manager.gameState.enemies.size)
        assertEquals(400f, manager.gameState.enemies[0].x)
    }

}


