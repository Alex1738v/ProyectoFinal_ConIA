package com.example.game3231102.model

import junit.framework.TestCase.assertEquals
import org.junit.Test

class ModelLivesPlayerTest {

    @Test
    fun player_startsWithThreeLives() {
        val player = Player()

        assertEquals(3, player.lives)
    }

    @Test
    fun player_canUpdateLives() {
        val player = Player()

        val updatedPlayer = player.copy(lives = 2)

        assertEquals(2, updatedPlayer.lives)
    }
}