
package com.example.game3231102.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import com.example.game3231102.controller.BulletController
import com.example.game3231102.controller.EnemyController
import com.example.game3231102.controller.CollisionController

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.GameState
import com.example.game3231102.model.GameStatus

import kotlin.random.Random

class GameManager(
    initialState: GameState = GameState()
) {

    // Estado observable de la partida
    var gameState: GameState by mutableStateOf(initialState)
        private set

    private val enemyController = EnemyController()

    private val bulletController = BulletController()

    private val collisionController = CollisionController()

    // Intervalo mínimo entre disparos
    private val MIN_SHOOT_INTERVAL = 500L

    // Momento del último disparo
    private var lastShootTime = 0L

    // Actualizar el estado completo
    fun updateGameState(newState: GameState) {
        gameState = newState
    }

    // Modificar el estado actual
    fun modifyGameState(
        update: (GameState) -> GameState
    ) {
        gameState = update(gameState)
    }

    // Generar un enemigo en una posición horizontal aleatoria
    fun generateEnemy(canvasWidth: Float) {
        val enemyWidth = 50f

        val randomX = Random.nextFloat() *
                (canvasWidth - enemyWidth).coerceAtLeast(0f)

        val newEnemy = Enemy(
            x = randomX,
            y = 0f
        )

        modifyGameState { state ->
            state.copy(
                enemies = state.enemies + newEnemy
            )
        }
    }

    // Actualizar el movimiento de los enemigos
    fun updateEnemies(
        canvasHeight: Float,
        speed: Float = 5f
    ) {
        modifyGameState { state ->

            val updatedEnemies = state.enemies
                .map { enemy ->
                    enemyController.moveEnemy(
                        enemy = enemy,
                        speed = speed
                    )
                }
                .filter { enemy ->
                    enemy.y < canvasHeight
                }

            state.copy(
                enemies = updatedEnemies
            )
        }
    }

    // Agregar un nuevo proyectil
    fun addBullet(bullet: Bullet) {
        modifyGameState { state ->
            state.copy(
                bullets = state.bullets + bullet
            )
        }
    }

    // Ejecutar disparo del jugador controlando la frecuencia
    fun shoot(speed: Float = 10f) {

        // Verificar que la partida esté activa
        if (gameState.status != GameStatus.PLAYING) {
            return
        }

        // Obtener el momento actual
        val currentTime = System.currentTimeMillis()

        // Controlar el intervalo entre disparos
        if (currentTime - lastShootTime < MIN_SHOOT_INTERVAL) {
            return
        }

        // Verificar que exista un jugador
        val player = gameState.player ?: return

        // Registrar el momento del disparo
        lastShootTime = currentTime

        // Crear proyectil desde la posición de la nave
        val newBullet = bulletController.createBullet(
            x = player.x + 27.5f,
            y = player.y,
            speed = speed
        )

        // Agregar proyectil al estado
        addBullet(newBullet)
    }

    // Actualizar y eliminar proyectiles fuera del escenario
    fun updateBullets(canvasHeight: Float) {

        modifyGameState { state ->

            val updatedBullets =
                bulletController.updateBullets(
                    bullets = state.bullets,
                    canvasHeight = canvasHeight
                )

            state.copy(
                bullets = updatedBullets
            )
        }
    }

    // Retirar un proyectil
    fun removeBullet(bullet: Bullet) {
        modifyGameState { state ->
            state.copy(
                bullets = state.bullets - bullet
            )
        }
    }

    // Detectar impactos entre proyectiles y enemigos
    fun detectBulletEnemyCollisions(): List<Pair<Bullet, Enemy>> {

        val currentState = gameState

        return currentState.bullets
            .filter { bullet -> bullet.isActive }
            .flatMap { bullet ->

                currentState.enemies.mapNotNull { enemy ->

                    if (
                        collisionController.checkBulletEnemyCollision(
                            bullet = bullet,
                            enemy = enemy
                        )
                    ) {
                        bullet to enemy
                    } else {
                        null
                    }
                }
            }
    }
}
