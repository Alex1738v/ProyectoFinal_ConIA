package com.example.game3231102.game.controller

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.text.style.LineHeightStyle
import com.example.game3231102.game.model.Player

class PlayerController {
    fun moveTo(
        player: Player,
        x: Float,
        y: Float,
        canvasWidth: Float,
        canvasHeight: Float
    ): Player{
        val shipWidth = 60f
        val shipHeight = 50f
        //Ajustar la posición de la nave dentro de los límites del área de juego
        val maxX = (canvasWidth - shipWidth).coerceAtLeast(minimumValue = 0f)
        val maxY = (canvasHeight - shipHeight).coerceAtLeast(minimumValue = 0f)
        //Restringir la posición de la nave dentro del área de juego
        val limitedx = x.coerceIn(0f, maxX)
        val limitedy = y.coerceIn(0f, maxY)
        return player.copy(
            x=limitedx,
            y=limitedy
        )
    }
}
