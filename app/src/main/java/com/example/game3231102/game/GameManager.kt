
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
import com.example.game3231102.model.Player

import kotlin.random.Random

class GameManager(
    initialState: GameState = GameState()
) {

    var gameState: GameState by mutableStateOf(initialState)
        private set

    private val enemyController = EnemyController()
    private val bulletController = BulletController()
    private val collisionController = CollisionController()

    private val MIN_SHOOT_INTERVAL = 500L
    private var lastShootTime = 0L

    // Puntuación necesaria para alcanzar la victoria
    private val VICTORY_SCORE = 100

    fun updateGameState(newState: GameState) {
        gameState = newState
    }

    fun modifyGameState(
        update: (GameState) -> GameState
    ) {
        gameState = update(gameState)
    }

    fun generateEnemy(canvasWidth: Float) {

        if (gameState.status != GameStatus.PLAYING) return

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

    fun updateEnemies(
        canvasHeight: Float,
        speed: Float = 5f
    ) {

        if (gameState.status != GameStatus.PLAYING) return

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

    fun addBullet(bullet: Bullet) {

        if (gameState.status != GameStatus.PLAYING) return

        modifyGameState { state ->
            state.copy(
                bullets = state.bullets + bullet
            )
        }
    }

    fun shoot(speed: Float = 10f) {

        if (gameState.status != GameStatus.PLAYING) return

        val currentTime = System.currentTimeMillis()

        if (currentTime - lastShootTime < MIN_SHOOT_INTERVAL) return

        val player = gameState.player ?: return

        lastShootTime = currentTime

        val newBullet = bulletController.createBullet(
            x = player.x + 27.5f,
            y = player.y,
            speed = speed
        )

        addBullet(newBullet)
    }

    fun updateBullets(canvasHeight: Float) {

        if (gameState.status != GameStatus.PLAYING) return

        modifyGameState { state ->

            val updatedBullets = bulletController.updateBullets(
                bullets = state.bullets,
                canvasHeight = canvasHeight
            )

            state.copy(
                bullets = updatedBullets
            )
        }
    }

    fun removeBullet(bullet: Bullet) {

        modifyGameState { state ->
            state.copy(
                bullets = state.bullets - bullet
            )
        }
    }

    fun detectBulletEnemyCollisions(): List<Pair<Bullet, Enemy>> {

        val currentState = gameState

        if (currentState.status != GameStatus.PLAYING) {
            return emptyList()
        }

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

    fun destroyHitEnemies(): Int {

        if (gameState.status != GameStatus.PLAYING) return 0

        var destroyedEnemies = 0

        modifyGameState { state ->

            val hitBulletIndexes = mutableSetOf<Int>()
            val hitEnemyIndexes = mutableSetOf<Int>()

            state.bullets.forEachIndexed { bulletIndex, bullet ->

                if (!bullet.isActive) return@forEachIndexed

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

            val newScore = state.score + destroyedEnemies * 10

            val newStatus = if (newScore >= VICTORY_SCORE) {
                GameStatus.VICTORY
            } else {
                state.status
            }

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
                },
                score = newScore,
                status = newStatus
            )
        }

        return destroyedEnemies
    }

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

    // HU-04-T05: Detectar impacto y controlar derrota
    fun handlePlayerEnemyCollision(): Boolean {

        var collisionDetected = false

        modifyGameState { state ->

            // No procesar impactos si la partida terminó
            if (state.status != GameStatus.PLAYING) {
                return@modifyGameState state
            }

            val player = state.player
                ?: return@modifyGameState state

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

            val remainingLives = (state.lives - 1).coerceAtLeast(0)

            state.copy(
                lives = remainingLives,
                enemies = state.enemies.filterNot {
                    it in hitEnemies
                },
                status = if (remainingLives == 0) {
                    GameStatus.GAME_OVER
                } else {
                    state.status
                },
                bullets = if (remainingLives == 0) {
                    emptyList()
                } else {
                    state.bullets
                }
            )
        }

        return collisionDetected
    }

    // Controlar daño y finalización de la partida
    fun damagePlayer() {

        modifyGameState { state ->

            if (state.status != GameStatus.PLAYING) {
                return@modifyGameState state
            }

            val remainingLives = (state.lives - 1).coerceAtLeast(0)

            state.copy(
                lives = remainingLives,
                status = if (remainingLives == 0) {
                    GameStatus.GAME_OVER
                } else {
                    state.status
                },
                bullets = if (remainingLives == 0) {
                    emptyList()
                } else {
                    state.bullets
                }
            )
        }
    }

    // Pausar partida
    fun pauseGame() {

        if (gameState.status == GameStatus.PLAYING) {
            modifyGameState {
                it.copy(status = GameStatus.PAUSED)
            }
        }
    }

    // Reanudar partida
    fun resumeGame() {

        if (gameState.status == GameStatus.PAUSED) {
            modifyGameState {
                it.copy(status = GameStatus.PLAYING)
            }
        }
    }

    // Reiniciar partida
    fun restartGame(initialPlayer: Player) {

        lastShootTime = 0L

        modifyGameState {

            GameState(
                player = initialPlayer,
                lives = 3,
                score = 0,
                status = GameStatus.PLAYING
            )
        }
    }
}
