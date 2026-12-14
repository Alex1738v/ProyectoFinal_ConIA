
package com.example.game3231102.game

import com.example.game3231102.model.Player
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.GameState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameManagerPlayerCollisionTest {

    @Test
    fun detectPlayerEnemyCollision_returnsTrueWhenColliding() {

        val manager = GameManager(
            initialState = GameState(
                player = Player(x = 100f, y = 100f),
                enemies = listOf(
                    Enemy(x = 110f, y = 110f)
                )
            )
        )

        assertTrue(manager.detectPlayerEnemyCollision())
    }

    @Test
    fun detectPlayerEnemyCollision_returnsFalseWhenNotColliding() {

        val manager = GameManager(
            initialState = GameState(
                player = Player(x = 100f, y = 100f),
                enemies = listOf(
                    Enemy(x = 300f, y = 300f)
                )
            )
        )

        assertFalse(manager.detectPlayerEnemyCollision())
    }

    @Test
    fun detectPlayerEnemyCollision_returnsFalseWithoutPlayer() {

        val manager = GameManager(
            initialState = GameState(
                enemies = listOf(
                    Enemy(x = 100f, y = 100f)
                )
            )
        )

        assertFalse(manager.detectPlayerEnemyCollision())
    }
}
