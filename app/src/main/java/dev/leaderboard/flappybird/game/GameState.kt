package dev.leaderboard.flappybird.game

data class Bird(
    val y: Float = 0.5f,           // Position as fraction of screen height (0-1)
    val velocity: Float = 0f,      // Vertical velocity
    val size: Float = 0.05f        // Size as fraction of screen width
)

data class Pipe(
    val x: Float,                  // Position as fraction of screen width (0-1)
    val gapY: Float,               // Center of gap as fraction of screen height
    val gapSize: Float = 0.25f,    // Gap size as fraction of screen height
    val width: Float = 0.15f,      // Pipe width as fraction of screen width
    val passed: Boolean = false    // Whether bird has passed this pipe
)

enum class GameStatus {
    READY,      // Waiting to start
    PLAYING,    // Game in progress
    GAME_OVER   // Bird hit pipe or ground
}

data class GameState(
    val bird: Bird = Bird(),
    val pipes: List<Pipe> = emptyList(),
    val score: Int = 0,
    val highScore: Int = 0,
    val status: GameStatus = GameStatus.READY
)
