
package com.example.game3231102.controller

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CollisionControllerTest {

    private val controller = CollisionController()

    @Test
    fun bulletEnemyCollision_WhenOverlapping_ReturnsTrue() {
        val bullet = Bullet(x = 20f, y = 20f)
        val enemy = Enemy(x = 20f, y = 25f)

        assertTrue(controller.checkBulletEnemyCollision(bullet, enemy))
    }

    @Test
    fun bulletEnemyCollision_WhenSeparated_ReturnsFalse() {
        val bullet = Bullet(x = 0f, y = 0f)
        val enemy = Enemy(x = 100f, y = 100f)

        assertFalse(controller.checkBulletEnemyCollision(bullet, enemy))
    }

    @Test
    fun bulletEnemyCollision_WhenTouchingEdges_ReturnsFalse() {
        val bullet = Bullet(x = 0f, y = 0f)
        val enemy = Enemy(x = 5f, y = 0f)

        assertFalse(controller.checkBulletEnemyCollision(bullet, enemy))
    }

    @Test
    fun bulletEnemyCollision_WhenBulletInactive_ReturnsFalse() {
        val bullet = Bullet(x = 20f, y = 20f, isActive = false)
        val enemy = Enemy(x = 20f, y = 20f)

        assertFalse(controller.checkBulletEnemyCollision(bullet, enemy))
    }

    @Test
    fun playerEnemyCollision_WhenOverlapping_ReturnsTrue() {
        val player = com.example.game3231102.model.Player(
            x = 20f,
            y = 20f
        )
        val enemy = Enemy(x = 20f, y = 20f)

        assertTrue(controller.checkPlayerEnemyCollision(player, enemy))
    }
}
