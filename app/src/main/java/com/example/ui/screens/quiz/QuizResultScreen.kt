package com.example.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyResult
import com.example.data.model.User
import com.example.ui.components.StreakBadge
import com.example.ui.theme.*

@Composable
fun QuizResultScreen(
    user: User?,
    result: DailyResult,
    onViewLeaderboard: () -> Unit,
    onViewProgress: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Navy900,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Celebration Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(GoldStreak, Color(0xFFB45309))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🎉", fontSize = 40.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "DAILY CHALLENGE COMPLETED!",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "You completed today's 15 questions across all 3 sectors.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate300,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main Score Highlight Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Navy800),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TOTAL DAILY SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        ),
                        color = BlueSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${result.totalScore} / 15",
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (result.percentage >= 80f) GreenProgramming.copy(alpha = 0.25f) else BluePrimary.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "${String.format("%.1f", result.percentage)}% Accuracy",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (result.percentage >= 80f) GreenLight else BlueSecondary
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Category Breakdown Section
            Text(
                text = "CATEGORY BREAKDOWN",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                ),
                color = Slate300
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3 Sector Result Rows
            SectorScoreRow(
                title = "APTITUDE",
                score = result.aptitudeScore,
                total = 5,
                iconRes = R.drawable.ic_sector_aptitude,
                accentColor = BluePrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            SectorScoreRow(
                title = "ENGLISH COMMUNICATION",
                score = result.englishScore,
                total = 5,
                iconRes = R.drawable.ic_sector_english,
                accentColor = OrangeEnglish
            )
            Spacer(modifier = Modifier.height(8.dp))
            SectorScoreRow(
                title = "PROGRAMMING",
                score = result.programmingScore,
                total = 5,
                iconRes = R.drawable.ic_sector_programming,
                accentColor = GreenProgramming
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Streak & Standing Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Navy800
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔥", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${user?.streak ?: 1} Day Streak",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldStreak
                        )
                        Text("Keep going tomorrow!", style = MaterialTheme.typography.labelSmall, color = Slate300)
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = Navy800
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏆", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Leaderboard",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BlueSecondary
                        )
                        Text("Updated Live", style = MaterialTheme.typography.labelSmall, color = Slate300)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Actions
            Button(
                onClick = onViewLeaderboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("result_btn_leaderboard"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Campus Leaderboard", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onViewProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("result_btn_progress"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text("View My Progress Analytics", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = onBackToDashboard,
                modifier = Modifier.testTag("result_btn_dashboard")
            ) {
                Text("Return to Dashboard", color = Slate300)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectorScoreRow(
    title: String,
    score: Int,
    total: Int,
    iconRes: Int,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Navy800,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "$score / $total",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
