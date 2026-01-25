package dev.leaderboard.flappybird.game

import kotlin.random.Random

class GameEngine {
    companion object {
        // Physics constants (per second, will be multiplied by deltaTime)
        private const val GRAVITY = 1.8f
        private const val JUMP_VELOCITY = -0.55f
        private const val PIPE_SPEED = 0.3f
        private const val PIPE_SPAWN_DISTANCE = 0.5f
        private const val MIN_GAP_Y = 0.25f
        private const val MAX_GAP_Y = 0.70f
        private const val GROUND_Y = 0.88f  // Match visual ground at 0.9
    }

    private var _state = GameState()
    val state: GameState get() = _state

    private var lastFrameTime: Long = 0

    fun start() {
        _state = GameState(
            bird = Bird(y = 0.5f, velocity = 0f),
            pipes = emptyList(),
            score = 0,
            highScore = _state.highScore,
            status = GameStatus.PLAYING
        )
        lastFrameTime = System.nanoTime()
        spawnPipe()
    }

    fun reset() {
        _state = _state.copy(
            bird = Bird(y = 0.5f, velocity = 0f),
            pipes = emptyList(),
            score = 0,
            status = GameStatus.READY
        )
    }

    fun jump() {
        if (_state.status == GameStatus.READY) {
            start()
        }
        if (_state.status == GameStatus.PLAYING) {
            _state = _state.copy(
                bird = _state.bird.copy(velocity = JUMP_VELOCITY)
            )
        }
    }

    fun update(frameTimeNanos: Long): GameState {
        if (_state.status != GameStatus.PLAYING) return _state

        // Calculate delta time in seconds
        val deltaTime = if (lastFrameTime == 0L) {
            0.016f // Default to ~60fps for first frame
        } else {
            ((frameTimeNanos - lastFrameTime) / 1_000_000_000f).coerceIn(0f, 0.1f)
        }
        lastFrameTime = frameTimeNanos

        // Update bird physics with delta time
        val bird = _state.bird
        val newVelocity = bird.velocity + GRAVITY * deltaTime
        val newY = (bird.y + newVelocity * deltaTime).coerceIn(0f, 1f)

        // Update pipes with delta time and mark passed pipes
        val pipeMovement = PIPE_SPEED * deltaTime
        var addedScore = 0

        val updatedPipes = _state.pipes
            .map { pipe ->
                val newX = pipe.x - pipeMovement
                val shouldMarkPassed = !pipe.passed && newX + pipe.width / 2 < 0.15f
                if (shouldMarkPassed) addedScore++
                pipe.copy(
                    x = newX,
                    passed = pipe.passed || shouldMarkPassed
                )
            }
            .filter { it.x > -it.width }

        // Spawn new pipes
        val pipesToAdd = if (updatedPipes.isEmpty() || updatedPipes.last().x < 1f - PIPE_SPAWN_DISTANCE) {
            listOf(createPipe())
        } else {
            emptyList()
        }

        // Check collisions
        val updatedBird = bird.copy(y = newY, velocity = newVelocity)
        val gameOver = checkCollision(updatedBird, updatedPipes)

        val newScore = _state.score + addedScore
        val newHighScore = maxOf(_state.highScore, newScore)

        _state = _state.copy(
            bird = updatedBird,
            pipes = updatedPipes + pipesToAdd,
            score = newScore,
            highScore = newHighScore,
            status = if (gameOver) GameStatus.GAME_OVER else GameStatus.PLAYING
        )

        return _state
    }

    // Legacy update for compatibility (uses System.nanoTime)
    fun update(): GameState = update(System.nanoTime())

    private fun createPipe(): Pipe {
        val gapY = Random.nextFloat() * (MAX_GAP_Y - MIN_GAP_Y) + MIN_GAP_Y
        return Pipe(x = 1f, gapY = gapY)
    }

    private fun spawnPipe() {
        val pipe = createPipe()
        _state = _state.copy(pipes = _state.pipes + pipe)
    }

    private fun checkCollision(bird: Bird, pipes: List<Pipe>): Boolean {
        // Check ground and ceiling (ground at GROUND_Y to match visual)
        if (bird.y <= 0.02f || bird.y >= GROUND_Y) return true

        // Bird hitbox
        val birdX = 0.15f
        val birdRadius = bird.size / 2

        for (pipe in pipes) {
            if (birdX + birdRadius > pipe.x && birdX - birdRadius < pipe.x + pipe.width) {
                val gapTop = pipe.gapY - pipe.gapSize / 2
                val gapBottom = pipe.gapY + pipe.gapSize / 2

                if (bird.y - birdRadius < gapTop || bird.y + birdRadius > gapBottom) {
                    return true
                }
            }
        }

        return false
    }

    fun setHighScore(score: Int) {
        _state = _state.copy(highScore = score)
    }
}
