package com.example.game3231102.controller

import com.example.game3231102.model.Bullet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class BulletControllerTest {

    private val controller = BulletController()

    // PRUEBA 1: Crear un proyectil
    @Test
    fun createBullet_createsBulletCorrectly() {

        val bullet = controller.createBullet(
            x = 100f,
            y = 400f
        )

        assertEquals(100f, bullet.x, 0.001f)
        assertEquals(400f, bullet.y, 0.001f)
        assertEquals(5f, bullet.width, 0.001f)
        assertEquals(15f, bullet.height, 0.001f)
        assertEquals(10f, bullet.speed, 0.001f)
        assertEquals(true, bullet.isActive)
    }

    // PRUEBA 2: Actualizar la posición
    @Test
    fun updateBullet_movesBulletUpward() {

        val bullet = Bullet(
            x = 100f,
            y = 400f,
            speed = 10f
        )

        val updatedBullet = controller.updateBullet(bullet)

        assertEquals(390f, updatedBullet.y, 0.001f)
    }

    // PRUEBA 3: Conservar proyectiles inactivos
    @Test
    fun updateBullet_doesNotMoveInactiveBullet() {

        val bullet = Bullet(
            x = 100f,
            y = 400f,
            isActive = false
        )

        val updatedBullet = controller.updateBullet(bullet)

        assertSame(bullet, updatedBullet)
        assertEquals(400f, updatedBullet.y, 0.001f)
    }

    // PRUEBA 4: Actualizar varios proyectiles
    @Test
    fun updateBullets_movesAllBullets() {

        val bullets = listOf(
            Bullet(x = 100f, y = 400f),
            Bullet(x = 200f, y = 300f),
            Bullet(x = 300f, y = 200f)
        )

        val updatedBullets = controller.updateBullets(
            bullets = bullets,
            canvasHeight = 800f
        )

        assertEquals(3, updatedBullets.size)
        assertEquals(390f, updatedBullets[0].y, 0.001f)
        assertEquals(290f, updatedBullets[1].y, 0.001f)
        assertEquals(190f, updatedBullets[2].y, 0.001f)
    }

    // PRUEBA 5: Verificar que el objeto original no cambia
    @Test
    fun updateBullet_doesNotModifyOriginalBullet() {

        val bullet = Bullet(
            x = 100f,
            y = 400f
        )

        val updatedBullet = controller.updateBullet(bullet)

        assertEquals(400f, bullet.y, 0.001f)
        assertEquals(390f, updatedBullet.y, 0.001f)
        assertNotSame(bullet, updatedBullet)
    }

    // PRUEBA 6: La lista original permanece intacta
    @Test
    fun updateBullets_doesNotModifyOriginalList() {

        val bullets = listOf(
            Bullet(x = 100f, y = 400f),
            Bullet(x = 200f, y = 300f)
        )

        val updatedBullets = controller.updateBullets(
            bullets = bullets,
            canvasHeight = 800f
        )

        assertEquals(400f, bullets[0].y, 0.001f)
        assertEquals(300f, bullets[1].y, 0.001f)

        assertEquals(390f, updatedBullets[0].y, 0.001f)
        assertEquals(290f, updatedBullets[1].y, 0.001f)
    }


}
