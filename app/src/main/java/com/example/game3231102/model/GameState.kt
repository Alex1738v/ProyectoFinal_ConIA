package com.example.game3231102.model

data class GameState(
    val player: Player? = null,
    val enemies: List<Enemy> = emptyList(),
    val bullets: List<Bullet> = emptyList(),
    val score: Int = 0,
    val lives: Int = 3,
    val status: GameStatus = GameStatus.MENU
)