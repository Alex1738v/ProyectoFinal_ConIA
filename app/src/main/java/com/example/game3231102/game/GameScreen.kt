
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import com.example.game3231102.controller.PlayerController
import com.example.game3231102.model.Player
import com.example.game3231102.model.GameStatus

import kotlinx.coroutines.delay

private const val AUTO_FIRE_INTERVAL = 500L
private const val BULLET_UPDATE_INTERVAL = 30L

@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {

    val gameManager = remember { GameManager() }
    val gameState = gameManager.gameState

    val playerController = remember { PlayerController() }

    var canvasWidth by remember { mutableStateOf(0f) }
    var canvasHeight by remember { mutableStateOf(0f) }

    LaunchedEffect(canvasHeight, gameState.status) {

        if (canvasHeight > 0f && gameState.status == GameStatus.PLAYING) {

            while (true) {
                delay(30L)
                gameManager.updateEnemies(canvasHeight)
            }
        }
    }

    LaunchedEffect(canvasWidth, gameState.status) {

        if (canvasWidth > 0f && gameState.status == GameStatus.PLAYING) {

            while (true) {
                delay(1500L)
                gameManager.generateEnemy(canvasWidth)
            }
        }
    }

    LaunchedEffect(gameState.status) {

        if (gameState.status == GameStatus.PLAYING) {

            while (true) {
                delay(AUTO_FIRE_INTERVAL)
                gameManager.shoot()
            }
        }
    }

    LaunchedEffect(canvasHeight, gameState.status) {

        if (canvasHeight > 0f && gameState.status == GameStatus.PLAYING) {

            while (true) {
                delay(BULLET_UPDATE_INTERVAL)

                gameManager.updateBullets(canvasHeight)
                gameManager.destroyHitEnemies()
                gameManager.handlePlayerEnemyCollision()
            }
        }
    }

    LaunchedEffect(gameState.status) {

        if (gameState.status == GameStatus.PLAYING) {

            while (true) {
                delay(30L)
                gameManager.updateExplosions()
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        GameCanvas(
            player = gameState.player,
            enemies = gameState.enemies,
            bullets = gameState.bullets,
            explosions = gameState.explosions,

            onCanvasSizeChanged = { width, height ->

                canvasWidth = width
                canvasHeight = height

                if (gameManager.gameState.player == null) {

                    gameManager.modifyGameState { state ->

                        state.copy(
                            player = playerController.moveTo(
                                player = Player(),
                                x = (width - 60f) / 2f,
                                y = height - 50f - 120f,
                                canvasWidth = width,
                                canvasHeight = height
                            ),
                            status = GameStatus.PLAYING
                        )
                    }
                }
            },

            onPlayerDrag = { dragX, dragY ->

                if (gameManager.gameState.status == GameStatus.PLAYING) {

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
                }
            },

            modifier = Modifier.fillMaxSize()
        )

        if (
            gameState.status == GameStatus.PLAYING ||
            gameState.status == GameStatus.PAUSED
        ) {

            Text(
                text = "Vidas: ${gameState.lives}  |  Puntos: ${gameState.score}",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                color = Color.White
            )
        }

        if (
            gameState.status == GameStatus.PLAYING ||
            gameState.status == GameStatus.PAUSED
        ) {

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {

                Button(
                    onClick = {
                        if (gameState.status == GameStatus.PLAYING) {
                            gameManager.pauseGame()
                        } else {
                            gameManager.resumeGame()
                        }
                    }
                ) {
                    Text(
                        if (gameState.status == GameStatus.PLAYING) {
                            "PAUSAR"
                        } else {
                            "REANUDAR"
                        }
                    )
                }

                if (gameState.status == GameStatus.PAUSED) {

                    Button(
                        onClick = {

                            val initialPlayer = playerController.moveTo(
                                player = Player(),
                                x = (canvasWidth - 60f) / 2f,
                                y = canvasHeight - 50f - 120f,
                                canvasWidth = canvasWidth,
                                canvasHeight = canvasHeight
                            )

                            gameManager.restartGame(initialPlayer)
                        }
                    ) {
                        Text("REINICIAR")
                    }
                }
            }
        }

        if (gameState.status == GameStatus.PAUSED) {

            Text(
                text = "JUEGO PAUSADO",
                modifier = Modifier.align(Alignment.Center),
                color = Color.Yellow
            )
        }

        if (gameState.status == GameStatus.PLAYING) {

            Button(
                onClick = {
                    gameManager.shoot()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Green
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 15.dp)
            ) {
                Text(
                    text = "DISPARAR",
                    color = Color.White
                )
            }
        }

        // Pantalla de derrota
        if (gameState.status == GameStatus.GAME_OVER) {

            GameOverScreen(
                finalScore = gameState.score,
                onRestart = {

                    val initialPlayer = playerController.moveTo(
                        player = Player(),
                        x = (canvasWidth - 60f) / 2f,
                        y = canvasHeight - 50f - 120f,
                        canvasWidth = canvasWidth,
                        canvasHeight = canvasHeight
                    )

                    gameManager.restartGame(initialPlayer)
                }
            )
        }

        // HU-04-T09: Pantalla de victoria
        if (gameState.status == GameStatus.VICTORY) {

            VictoryScreen(
                finalScore = gameState.score,
                onRestart = {

                    val initialPlayer = playerController.moveTo(
                        player = Player(),
                        x = (canvasWidth - 60f) / 2f,
                        y = canvasHeight - 50f - 120f,
                        canvasWidth = canvasWidth,
                        canvasHeight = canvasHeight
                    )

                    gameManager.restartGame(initialPlayer)
                }
            )
        }
    }
}
