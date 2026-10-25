package com.example.game3231102.game.controller

import com.example.game3231102.game.model.Player

class PlayerController {
    fun moveTo(
        player: Player,
        x: Float,
        y: Float
    ): Player{
        return player.copy(
            x=x,
            y=y
        )
    }
}
