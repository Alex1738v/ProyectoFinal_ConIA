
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
import com.example.game3231102.controller.PlayerController
import com.example.game3231102.model.Player
import kotlinx.coroutines.delay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.game3231102.model.GameStatus

@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {
    // Administrador central de la partida
    val gameManager = remember { GameManager() }

    // Estado observable
    val gameState = gameManager.gameState

    // Controlador del jugador
    val playerController = remember { PlayerController() }

    // Dimensiones del escenario
    var canvasWidth by remember { mutableStateOf(0f) }
    var canvasHeight by remember { mutableStateOf(0f) }

    // Actualización del movimiento de enemigos
    LaunchedEffect(canvasHeight) {
        if (canvasHeight > 0f) {
            while (true) {
                delay(30L)
                gameManager.updateEnemies(canvasHeight)
            }
        }
    }

    // Generación periódica de enemigos
    LaunchedEffect(canvasWidth) {
        if (canvasWidth > 0f) {
            while (true) {
                delay(1500L)
                gameManager.generateEnemy(canvasWidth)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        GameCanvas(
            player = gameState.player,
            enemies = gameState.enemies,

            // Obtener dimensiones e inicializar jugador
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

            // Movimiento táctil del jugador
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
                .padding(bottom = 15.dp)
        ) {

            Button(
                onClick = {
                    gameManager.shoot()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {
                Text(
                    text = "DISPARAR",
                    color = Color.White
                )
            }
        }
    }
}
