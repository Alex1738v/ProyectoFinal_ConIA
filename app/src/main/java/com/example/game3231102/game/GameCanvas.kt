
package com.example.game3231102.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.pointerInput

import com.example.game3231102.model.Player
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Explosion

@Composable
fun GameCanvas(
    player: Player?,
    enemies: List<Enemy>,
    bullets: List<Bullet>,
    explosions: List<Explosion>,
    onCanvasSizeChanged: (width: Float, height: Float) -> Unit,
    onPlayerDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(player) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onPlayerDrag(dragAmount.x, dragAmount.y)
                }
            }
            .onSizeChanged { size: IntSize ->
                onCanvasSizeChanged(
                    size.width.toFloat(),
                    size.height.toFloat()
                )
            }
    ) {

        // Dibujar el fondo del escenario
        drawRect(
            color = Color.Black,
            size = size
        )

        // Dibujar la nave del jugador como un rombo cian
        player?.let { ship ->

            val shipWidth = 60f
            val shipHeight = 50f

            val shipPath = Path().apply {
                moveTo(
                    x = ship.x + shipWidth / 2f,
                    y = ship.y
                )
                lineTo(
                    x = ship.x + shipWidth,
                    y = ship.y + shipHeight / 2f
                )
                lineTo(
                    x = ship.x + shipWidth / 2f,
                    y = ship.y + shipHeight
                )
                lineTo(
                    x = ship.x,
                    y = ship.y + shipHeight / 2f
                )
                close()
            }

            drawPath(
                path = shipPath,
                color = Color.Cyan
            )
        }

        // Dibujar enemigos como triángulos invertidos blancos
        enemies.forEach { enemy ->

            val enemyPath = Path().apply {
                moveTo(
                    x = enemy.x,
                    y = enemy.y
                )
                lineTo(
                    x = enemy.x + enemy.width,
                    y = enemy.y
                )
                lineTo(
                    x = enemy.x + enemy.width / 2f,
                    y = enemy.y + enemy.height
                )
                close()
            }

            drawPath(
                path = enemyPath,
                color = Color.White
            )
        }

        // T06: Dibujar los proyectiles
        bullets.forEach { bullet ->

            if (bullet.isActive) {
                drawRect(
                    color = Color.Yellow,
                    topLeft = Offset(
                        x = bullet.x,
                        y = bullet.y
                    ),
                    size = Size(
                        width = bullet.width,
                        height = bullet.height
                    )
                )
            }
        }

        // T08: Dibujar explosiones
        explosions.forEach { explosion ->

            val radius = 10f + explosion.progress * 25f
            val alpha = 1f - explosion.progress

            drawCircle(
                color = Color.Yellow.copy(alpha = alpha),
                radius = radius,
                center = Offset(explosion.x, explosion.y)
            )

            drawCircle(
                color = Color.Red.copy(alpha = alpha),
                radius = radius * 0.6f,
                center = Offset(explosion.x, explosion.y)
            )
        }
    }
}
