package com.example.game3231102.model
import com.example.game3231102.model.Explosion

data class GameState(
    val player: Player? = null,
    val enemies: List<Enemy> = emptyList(),
    val bullets: List<Bullet> = emptyList(),
    val explosions: List<Explosion> = emptyList(),
    val score: Int = 0,
    val lives: Int = 3,
    val status: GameStatus = GameStatus.MENU
)