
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
import com.example.game3231102.model.Explosion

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


    // Eliminar enemigos y proyectiles que reciben impactos
    fun destroyHitEnemies(): Int {

        var destroyedEnemies = 0

        modifyGameState { state ->

            val hitBulletIndexes = mutableSetOf<Int>()
            val hitEnemyIndexes = mutableSetOf<Int>()

            state.bullets.forEachIndexed { bulletIndex, bullet ->

                if (!bullet.isActive) return@forEachIndexed

                // Buscar el primer enemigo impactado por este proyectil
                val enemyIndex = state.enemies.indices.firstOrNull { index ->

                    index !in hitEnemyIndexes &&
                            collisionController.checkBulletEnemyCollision(
                                bullet = bullet,
                                enemy = state.enemies[index]
                            )
                }

                if (enemyIndex != null) {
                    hitBulletIndexes.add(bulletIndex)
                    hitEnemyIndexes.add(enemyIndex)
                }
            }

            destroyedEnemies = hitEnemyIndexes.size

            state.copy(
                bullets = state.bullets.filterIndexed { index, _ ->
                    index !in hitBulletIndexes
                },
                enemies = state.enemies.filterIndexed { index, _ ->
                    index !in hitEnemyIndexes
                },
                explosions = state.explosions + hitEnemyIndexes.map { index ->
                    val enemy = state.enemies[index]

                    Explosion(
                        x = enemy.x + enemy.width / 2f,
                        y = enemy.y + enemy.height / 2f
                    )
                }
            )
        }

        return destroyedEnemies
    }

    // T08: Actualizar duración de las explosiones
    fun updateExplosions() {

        modifyGameState { state ->

            val updatedExplosions = state.explosions
                .map { explosion ->
                    explosion.copy(
                        progress = explosion.progress + 0.06f
                    )
                }
                .filter { explosion ->
                    explosion.progress < 1f
                }

            state.copy(
                explosions = updatedExplosions
            )
        }
    }

    // HU-04-T03: Detectar impacto y descontar una vida
    fun handlePlayerEnemyCollision(): Boolean {

        var collisionDetected = false

        modifyGameState { state ->

            if (state.status != GameStatus.PLAYING) {
                return@modifyGameState state
            }

            val player = state.player
                ?: return@modifyGameState state

            // Identificar enemigos que impactaron la nave
            val hitEnemies = state.enemies.filter { enemy ->

                collisionController.checkPlayerEnemyCollision(
                    player = player,
                    enemy = enemy
                )
            }

            if (hitEnemies.isEmpty()) {
                return@modifyGameState state
            }

            collisionDetected = true

            state.copy(
                lives = (state.lives - 1).coerceAtLeast(0),
                enemies = state.enemies.filterNot {
                    it in hitEnemies
                }
            )
        }

        return collisionDetected
    }

    fun damagePlayer() {

        if (gameState.status != GameStatus.PLAYING) return

        modifyGameState { state ->

            state.copy(
                lives = (state.lives - 1).coerceAtLeast(0)
            )
        }
    }

}
