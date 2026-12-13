
package com.example.game3231102.game

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.GameState
import com.example.game3231102.model.Player
import com.example.game3231102.model.GameStatus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameManagerTest {

    // Prueba 1: colección inicialmente vacía
    @Test
    fun bulletsInitiallyEmpty() {
        val manager = GameManager()

        assertTrue(manager.gameState.bullets.isEmpty())
    }

    // Prueba 2: agregar un proyectil
    @Test
    fun addBulletSuccessfully() {
        val manager = GameManager()
        val bullet = Bullet(x = 100f, y = 400f)

        manager.addBullet(bullet)

        assertEquals(1, manager.gameState.bullets.size)
        assertEquals(bullet, manager.gameState.bullets[0])
    }

    // Prueba 3: agregar varios proyectiles
    @Test
    fun addMultipleBullets() {
        val manager = GameManager()

        manager.addBullet(Bullet(x = 100f, y = 400f))
        manager.addBullet(Bullet(x = 200f, y = 300f))
        manager.addBullet(Bullet(x = 300f, y = 200f))

        assertEquals(3, manager.gameState.bullets.size)
    }

    // Prueba 4: actualizar proyectiles
    @Test
    fun updateBulletsSuccessfully() {
        val initialBullet = Bullet(
            x = 100f,
            y = 400f,
            speed = 10f
        )

        val manager = GameManager(
            initialState = GameState(
                bullets = listOf(initialBullet)
            )
        )

        manager.updateBullets(canvasHeight = 800f)

        assertEquals(
            390f,
            manager.gameState.bullets[0].y,
            0.001f
        )
    }

    // Prueba 5: retirar un proyectil
    @Test
    fun removeBulletSuccessfully() {
        val manager = GameManager()
        val bullet = Bullet(x = 100f, y = 400f)

        manager.addBullet(bullet)
        manager.removeBullet(bullet)

        assertTrue(manager.gameState.bullets.isEmpty())
    }

    // Prueba 6: comprobar inmutabilidad del estado
    @Test
    fun stateChangesWithoutModifyingOriginalState() {
        val originalBullet = Bullet(x = 100f, y = 400f)

        val originalState = GameState(
            bullets = listOf(originalBullet)
        )

        val manager = GameManager(originalState)

        manager.addBullet(Bullet(x = 200f, y = 300f))

        assertEquals(1, originalState.bullets.size)
        assertEquals(2, manager.gameState.bullets.size)
        assertNotSame(originalState, manager.gameState)
        assertFalse(manager.gameState.bullets.isEmpty())
    }

    // Prueba 7: disparar durante una partida activa
    @Test
    fun shootSuccessfullyWhenPlaying() {

        val player = Player()

        val manager = GameManager(
            initialState = GameState(
                player = player,
                status = GameStatus.PLAYING
            )
        )

        manager.shoot()

        assertEquals(1, manager.gameState.bullets.size)

        assertEquals(
            player.x + 27.5f,
            manager.gameState.bullets[0].x,
            0.001f
        )

        assertEquals(
            player.y,
            manager.gameState.bullets[0].y,
            0.001f
        )
    }

    // Prueba 8: impedir disparos durante MENU
    @Test
    fun shootNotAllowedInMenu() {

        val manager = GameManager(
            initialState = GameState(
                player = Player(),
                status = GameStatus.MENU
            )
        )

        manager.shoot()

        assertTrue(manager.gameState.bullets.isEmpty())
    }

    // Prueba 9: impedir disparos sin jugador
    @Test
    fun shootWithoutPlayer() {

        val manager = GameManager(
            initialState = GameState(
                player = null,
                status = GameStatus.PLAYING
            )
        )

        manager.shoot()

        assertTrue(manager.gameState.bullets.isEmpty())
    }

    // Prueba 10: generar varios proyectiles durante PLAYING
    @Test
    fun multipleShotsSuccessfullyWhenPlaying() {

        val manager = GameManager(
            initialState = GameState(
                player = Player(),
                status = GameStatus.PLAYING
            )
        )

        manager.shoot()
        manager.shoot()
        manager.shoot()

        assertEquals(3, manager.gameState.bullets.size)
    }

    // Prueba 11: impedir nuevos disparos cuando la partida no está activa
    @Test
    fun shotsStoppedWhenGameIsNotPlaying() {

        val manager = GameManager(
            initialState = GameState(
                player = Player(),
                status = GameStatus.PLAYING
            )
        )

        manager.shoot()

        assertEquals(1, manager.gameState.bullets.size)

        manager.modifyGameState { state ->
            state.copy(status = GameStatus.MENU)
        }

        manager.shoot()
        manager.shoot()

        assertEquals(1, manager.gameState.bullets.size)
    }
}
