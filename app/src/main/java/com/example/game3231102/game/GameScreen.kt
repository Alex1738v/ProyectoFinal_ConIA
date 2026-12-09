package com.example.game3231102.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.game3231102.controller.EnemyController
import com.example.game3231102.controller.PlayerController
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.Player
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {
    // Crear el administrador de la partida
    val gameManager = remember { GameManager() }

    // Obtener el estado observable del videojuego
    val gameState = gameManager.gameState

    // Crear los controladores
    val playerController = remember { PlayerController() }
    val enemyController = remember { EnemyController() }

    // Dimensiones del escenario
    var canvasWidth by remember { mutableStateOf(0f) }
    var canvasHeight by remember { mutableStateOf(0f) }

    // Generar enemigos aleatoriamente
    fun generateEnemy() {
        val enemyWidth = 50f

        val randomX = Random.nextFloat() *
                (canvasWidth - enemyWidth).coerceAtLeast(0f)

        val newEnemy = Enemy(
            x = randomX,
            y = 0f
        )

        gameManager.modifyGameState { state ->
            state.copy(
                enemies = state.enemies + newEnemy
            )
        }
    }

    // Movimiento automático de los enemigos
    LaunchedEffect(canvasHeight) {
        while (true) {
            delay(30L)

            gameManager.modifyGameState { state ->

                val updatedEnemies = state.enemies
                    .map { enemy ->
                        enemyController.moveEnemy(
                            enemy = enemy,
                            speed = 5f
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
    }

    // Generación periódica de enemigos
    LaunchedEffect(canvasWidth) {
        while (true) {
            delay(1500L)
            generateEnemy()
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        GameCanvas(
            player = gameState.player,
            enemies = gameState.enemies,

            // Obtener las dimensiones del escenario
            onCanvasSizeChanged = { width, height ->

                canvasWidth = width
                canvasHeight = height

                // Inicializar al jugador una sola vez
                if (gameManager.gameState.player == null) {

                    gameManager.modifyGameState { state ->

                        state.copy(
                            player = playerController.moveTo(
                                player = Player(),
                                x = (width - 60f) / 2f,
                                y = height - 50f - 120f,
                                canvasWidth = width,
                                canvasHeight = height
                            )
                        )
                    }
                }
            },

            // Controlar el movimiento táctil del jugador
            onPlayerDrag = { dragX, dragY ->

                gameManager.gameState.player?.let { currentPlayer ->

                    gameManager.modifyGameState { state ->

                        state.copy(
                            player = playerController.moveTo(
                                player = currentPlayer,
                                x = currentPlayer.x + (dragX * 2.8f),
                                y = currentPlayer.y + (dragY * 2.8f),
                                canvasWidth = canvasWidth,
                                canvasHeight = canvasHeight
                            )
                        )
                    }
                }
            },

            modifier = Modifier.fillMaxSize()
        )

        Text(
            text = "Space Shooter",
            modifier = Modifier.align(Alignment.TopCenter),
            color = Color.White
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        ) {
        }
    }
}
