package dev.leaderboard.flappybird.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameOverScreen(
    score: Int,
    highScore: Int,
    isNewHighScore: Boolean,
    isLoggedIn: Boolean,
    isSubmitting: Boolean,
    onPlayAgain: () -> Unit,
    onViewLeaderboard: () -> Unit,
    onLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "GAME OVER",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE74C3C)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Score display
                Text(
                    text = "Score",
                    fontSize = 18.sp,
                    color = Color.Gray
                )
                Text(
                    text = "$score",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50)
                )

                if (isNewHighScore) {
                    Text(
                        text = "NEW HIGH SCORE!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE67E22)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Best: $highScore",
                    fontSize = 18.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = Color(0xFF3498DB)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Submitting score...",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Play Again button
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF27AE60)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Play Again",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Leaderboard button
                OutlinedButton(
                    onClick = onViewLeaderboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "View Leaderboard",
                        fontSize = 16.sp,
                        color = Color(0xFF3498DB)
                    )
                }

                if (!isLoggedIn) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = onLogin) {
                        Text(
                            text = "Sign in to save scores globally",
                            fontSize = 14.sp,
                            color = Color(0xFF9B59B6)
                        )
                    }
                }
            }
        }
    }
}
