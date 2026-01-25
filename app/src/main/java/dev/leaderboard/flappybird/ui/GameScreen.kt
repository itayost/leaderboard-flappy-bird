package dev.leaderboard.flappybird.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.leaderboard.flappybird.game.GameEngine
import dev.leaderboard.flappybird.game.GameStatus
import dev.leaderboard.flappybird.game.Pipe
import kotlinx.coroutines.isActive
import androidx.compose.ui.graphics.drawscope.withTransform

// Colors
val SkyBlue = Color(0xFF87CEEB)
val GrassGreen = Color(0xFF228B22)
val PipeGreen = Color(0xFF2E8B57)
val PipeDarkGreen = Color(0xFF1E6B47)
val BirdYellow = Color(0xFFFFD700)
val BirdOrange = Color(0xFFFF8C00)
val GroundBrown = Color(0xFF8B4513)

@Composable
fun GameScreen(
    gameEngine: GameEngine,
    onGameOver: (Int) -> Unit
) {
    var gameState by remember { mutableStateOf(gameEngine.state) }
    val currentOnGameOver by rememberUpdatedState(onGameOver)

    // Single game loop with proper frame timing
    LaunchedEffect(gameState.status) {
        if (gameState.status == GameStatus.PLAYING) {
            var lastStatus = GameStatus.PLAYING

            while (isActive && gameState.status == GameStatus.PLAYING) {
                // Use withFrameNanos for proper frame synchronization
                withFrameNanos { frameTimeNanos ->
                    val newState = gameEngine.update(frameTimeNanos)

                    // Check for game over transition
                    if (lastStatus == GameStatus.PLAYING && newState.status == GameStatus.GAME_OVER) {
                        currentOnGameOver(newState.score)
                    }
                    lastStatus = newState.status
                    gameState = newState
                }
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                when (gameState.status) {
                    GameStatus.READY, GameStatus.PLAYING -> {
                        gameEngine.jump()
                        gameState = gameEngine.state
                    }
                    GameStatus.GAME_OVER -> {
                        // Handled by overlay
                    }
                }
            }
    ) {
        // Game canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGame(gameState)
        }

        // Score display
        if (gameState.status == GameStatus.PLAYING) {
            Text(
                text = "${gameState.score}",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 100.dp)
            )
        }

        // Ready screen overlay
        if (gameState.status == GameStatus.READY) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "FLAPPY BIRD",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Tap to Start",
                    fontSize = 24.sp,
                    color = Color.White
                )
                if (gameState.highScore > 0) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Best: ${gameState.highScore}",
                        fontSize = 20.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGame(state: dev.leaderboard.flappybird.game.GameState) {
    val width = size.width
    val height = size.height

    // Draw pipes
    state.pipes.forEach { pipe ->
        drawPipe(pipe, width, height)
    }

    // Draw ground
    drawRect(
        color = GroundBrown,
        topLeft = Offset(0f, height * 0.9f),
        size = Size(width, height * 0.1f)
    )
    drawRect(
        color = GrassGreen,
        topLeft = Offset(0f, height * 0.9f),
        size = Size(width, height * 0.02f)
    )

    // Draw bird
    drawBird(state.bird.y, state.bird.velocity, state.bird.size, width, height)
}

private fun DrawScope.drawPipe(pipe: Pipe, width: Float, height: Float) {
    val pipeX = pipe.x * width
    val pipeWidth = pipe.width * width
    val gapTop = (pipe.gapY - pipe.gapSize / 2) * height
    val gapBottom = (pipe.gapY + pipe.gapSize / 2) * height
    val capHeight = 30f
    val capOverhang = 8f

    // Top pipe (clamp height to avoid negative)
    val topPipeHeight = (gapTop - capHeight).coerceAtLeast(0f)
    if (topPipeHeight > 0) {
        drawRect(
            color = PipeGreen,
            topLeft = Offset(pipeX, 0f),
            size = Size(pipeWidth, topPipeHeight)
        )
    }
    // Top pipe cap
    drawRect(
        color = PipeDarkGreen,
        topLeft = Offset(pipeX - capOverhang, (gapTop - capHeight).coerceAtLeast(0f)),
        size = Size(pipeWidth + capOverhang * 2, capHeight)
    )

    // Bottom pipe
    val bottomPipeHeight = (height - gapBottom - capHeight).coerceAtLeast(0f)
    if (bottomPipeHeight > 0) {
        drawRect(
            color = PipeGreen,
            topLeft = Offset(pipeX, gapBottom + capHeight),
            size = Size(pipeWidth, bottomPipeHeight)
        )
    }
    // Bottom pipe cap
    drawRect(
        color = PipeDarkGreen,
        topLeft = Offset(pipeX - capOverhang, gapBottom),
        size = Size(pipeWidth + capOverhang * 2, capHeight)
    )
}

private fun DrawScope.drawBird(y: Float, velocity: Float, birdSize: Float, width: Float, height: Float) {
    val birdX = width * 0.15f
    val birdY = y * height
    val radius = birdSize * width

    // Rotation based on velocity (adjusted for new velocity scale)
    val rotation = (velocity * 150).coerceIn(-30f, 90f)

    rotate(rotation, pivot = Offset(birdX, birdY)) {
        // Body
        drawCircle(
            color = BirdYellow,
            radius = radius,
            center = Offset(birdX, birdY)
        )

        // Wing
        drawCircle(
            color = BirdOrange,
            radius = radius * 0.5f,
            center = Offset(birdX - radius * 0.3f, birdY + radius * 0.2f)
        )

        // Eye
        drawCircle(
            color = Color.White,
            radius = radius * 0.35f,
            center = Offset(birdX + radius * 0.3f, birdY - radius * 0.2f)
        )
        drawCircle(
            color = Color.Black,
            radius = radius * 0.15f,
            center = Offset(birdX + radius * 0.4f, birdY - radius * 0.2f)
        )

        // Beak
        val beakPath = Path().apply {
            moveTo(birdX + radius, birdY)
            lineTo(birdX + radius * 1.5f, birdY + radius * 0.2f)
            lineTo(birdX + radius, birdY + radius * 0.4f)
            close()
        }
        drawPath(beakPath, color = BirdOrange)
    }
}
