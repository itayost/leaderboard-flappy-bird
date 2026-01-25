package dev.leaderboard.flappybird

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import dev.leaderboard.flappybird.game.GameEngine
import dev.leaderboard.flappybird.ui.*
import dev.leaderboard.sdk.core.models.ScoreEntry
import dev.leaderboard.sdk.game.LeaderboardGameSDK
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "FlappyBird"
    }

    private val gameEngine = GameEngine()
    private var leaderboardId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get API key from BuildConfig (set in local.properties)
        val apiKey = BuildConfig.LEADERBOARD_API_KEY
        if (apiKey.isBlank()) {
            Log.e(TAG, "API Key not configured! Add LEADERBOARD_API_KEY to local.properties")
        }

        // Initialize SDK
        LeaderboardGameSDK.init(
            context = applicationContext,
            apiKey = apiKey
        )

        // Try to restore session and setup
        lifecycleScope.launch {
            tryAutoRestore()
            setupLeaderboard()
        }

        setContent {
            FlappyBirdApp()
        }
    }

    private suspend fun tryAutoRestore() {
        try {
            val player = LeaderboardGameSDK.tryAutoRestore()
            if (player != null) {
                Log.d(TAG, "Session restored: ${player.username}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Auto restore failed: ${e.message}")
        }
    }

    private suspend fun setupLeaderboard() {
        try {
            // Check if leaderboard exists, create if not
            val leaderboards = LeaderboardGameSDK.getLeaderboards()
            val existing = leaderboards.leaderboards.find { it.name == "Flappy Bird" }

            if (existing != null) {
                leaderboardId = existing._id
                Log.d(TAG, "Using existing leaderboard: ${existing._id}")
            } else {
                val newLeaderboard = LeaderboardGameSDK.createLeaderboard(
                    name = "Flappy Bird",
                    sortOrder = "desc"
                )
                leaderboardId = newLeaderboard._id
                Log.d(TAG, "Created new leaderboard: ${newLeaderboard._id}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Leaderboard setup failed: ${e.message}")
        }
    }

    @Composable
    fun FlappyBirdApp() {
        var showGameOver by remember { mutableStateOf(false) }
        var showLeaderboard by remember { mutableStateOf(false) }
        var showAuth by remember { mutableStateOf(false) }

        var lastScore by remember { mutableIntStateOf(0) }
        var highScore by remember { mutableIntStateOf(0) }
        var isNewHighScore by remember { mutableStateOf(false) }
        var isSubmitting by remember { mutableStateOf(false) }
        var gameKey by remember { mutableIntStateOf(0) }

        var leaderboardScores by remember { mutableStateOf<List<ScoreEntry>>(emptyList()) }
        var leaderboardLoading by remember { mutableStateOf(false) }
        var playerRank by remember { mutableStateOf<Int?>(null) }

        var authLoading by remember { mutableStateOf(false) }
        var authError by remember { mutableStateOf<String?>(null) }

        // Track login state - updated after auth success
        var isLoggedIn by remember { mutableStateOf(LeaderboardGameSDK.isLoggedIn()) }

        Box(modifier = Modifier.fillMaxSize()) {
            // Main game - key forces recreation on reset
            key(gameKey) {
                GameScreen(
                    gameEngine = gameEngine,
                    onGameOver = { score ->
                    lastScore = score
                    isNewHighScore = score > highScore
                    if (isNewHighScore) {
                        highScore = score
                        gameEngine.setHighScore(score)
                    }
                    showGameOver = true

                    // Submit score using safe let to avoid race condition
                    Log.d(TAG, "Game over - leaderboardId: $leaderboardId, player: ${LeaderboardGameSDK.getCurrentPlayer()}")
                    leaderboardId?.let { lbId ->
                        if (LeaderboardGameSDK.getCurrentPlayer() != null) {
                            isSubmitting = true
                            lifecycleScope.launch {
                                try {
                                    LeaderboardGameSDK.submitScore(
                                        leaderboardId = lbId,
                                        score = score.toLong()
                                    )
                                    Log.d(TAG, "Score submitted: $score")
                                } catch (e: Exception) {
                                    Log.e(TAG, "Failed to submit score: ${e.message}")
                                } finally {
                                    isSubmitting = false
                                }
                            }
                        }
                    }
                }
                )
            }

            // Game Over overlay
            if (showGameOver) {
                GameOverScreen(
                    score = lastScore,
                    highScore = highScore,
                    isNewHighScore = isNewHighScore,
                    isLoggedIn = isLoggedIn,
                    isSubmitting = isSubmitting,
                    onPlayAgain = {
                        showGameOver = false
                        gameEngine.reset()
                        gameKey++
                    },
                    onViewLeaderboard = {
                        showLeaderboard = true
                        leaderboardLoading = true
                        lifecycleScope.launch {
                            loadLeaderboard(
                                onLoaded = { scores, rank ->
                                    leaderboardScores = scores
                                    playerRank = rank
                                    leaderboardLoading = false
                                },
                                onError = {
                                    leaderboardLoading = false
                                }
                            )
                        }
                    },
                    onLogin = {
                        showAuth = true
                    }
                )
            }

            // Leaderboard overlay
            if (showLeaderboard) {
                LeaderboardScreen(
                    scores = leaderboardScores,
                    isLoading = leaderboardLoading,
                    currentPlayerRank = playerRank,
                    onClose = { showLeaderboard = false }
                )
            }

            // Auth overlay
            if (showAuth) {
                AuthScreen(
                    isLoading = authLoading,
                    error = authError,
                    onLogin = { email, password ->
                        authLoading = true
                        authError = null
                        lifecycleScope.launch {
                            try {
                                val authResponse = LeaderboardGameSDK.login(email, password)
                                // Create player if none exists for this user
                                if (LeaderboardGameSDK.getCurrentPlayer() == null) {
                                    LeaderboardGameSDK.registerPlayer(authResponse.user.username)
                                    LeaderboardGameSDK.linkToUser(authResponse.token)
                                }
                                Log.d(TAG, "Login successful")
                                isLoggedIn = true
                                showAuth = false
                            } catch (e: HttpException) {
                                authError = when (e.code()) {
                                    401 -> "Invalid email or password"
                                    404 -> "Account not found"
                                    else -> "Login failed: ${e.code()}"
                                }
                            } catch (e: IOException) {
                                authError = "Network error. Please try again."
                            } catch (e: Exception) {
                                authError = "Login failed: ${e.message}"
                            } finally {
                                authLoading = false
                            }
                        }
                    },
                    onRegister = { email, password, username ->
                        authLoading = true
                        authError = null
                        lifecycleScope.launch {
                            try {
                                LeaderboardGameSDK.register(email, password, username)
                                Log.d(TAG, "Registration successful")
                                isLoggedIn = true
                                showAuth = false
                            } catch (e: HttpException) {
                                val errorBody = e.response()?.errorBody()?.string()
                                authError = when (e.code()) {
                                    400 -> errorBody?.let {
                                        if (it.contains("email")) "Invalid email format"
                                        else if (it.contains("password")) "Password must be 8+ characters"
                                        else "Invalid data"
                                    } ?: "Invalid data"
                                    409 -> "Email already registered"
                                    else -> "Registration failed: ${e.code()}"
                                }
                            } catch (e: IOException) {
                                authError = "Network error. Please try again."
                            } catch (e: Exception) {
                                authError = "Registration failed: ${e.message}"
                            } finally {
                                authLoading = false
                            }
                        }
                    },
                    onClose = {
                        showAuth = false
                        authError = null
                    }
                )
            }
        }
    }

    private suspend fun loadLeaderboard(
        onLoaded: (List<ScoreEntry>, Int?) -> Unit,
        onError: () -> Unit
    ) {
        try {
            val lbId = leaderboardId
            if (lbId == null) {
                onLoaded(emptyList(), null)
                return
            }

            val response = LeaderboardGameSDK.getTopScores(lbId, limit = 20)

            var rank: Int? = null
            try {
                val player = LeaderboardGameSDK.getCurrentPlayer()
                if (player != null) {
                    val rankResponse = LeaderboardGameSDK.getPlayerRank(lbId)
                    rank = rankResponse.rank
                }
            } catch (e: Exception) {
                // Player might not have any scores yet
            }

            onLoaded(response.scores, rank)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load leaderboard: ${e.message}")
            onError()
        }
    }
}
