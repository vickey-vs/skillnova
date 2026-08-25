package com.example.ui.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.SectorCard
import com.example.ui.components.StreakBadge
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    user: User?,
    todayAttempts: List<DailyAttempt>,
    todayResult: DailyResult?,
    leaderboardEntries: List<LeaderboardEntry>,
    showReminderBanner: Boolean,
    onDismissReminder: () -> Unit,
    onStartSector: (Sector) -> Unit,
    onViewLeaderboard: () -> Unit,
    onViewProgress: () -> Unit,
    onConfigureReminder: () -> Unit
) {
    val scrollState = rememberScrollState()

    val aptAttempts = todayAttempts.filter { it.category == Sector.APTITUDE }
    val engAttempts = todayAttempts.filter { it.category == Sector.ENGLISH }
    val progAttempts = todayAttempts.filter { it.category == Sector.PROGRAMMING }

    val aptScore = aptAttempts.count { it.isCorrect }
    val engScore = engAttempts.count { it.isCorrect }
    val progScore = progAttempts.count { it.isCorrect }

    val totalAnswered = (aptAttempts.size.coerceAtMost(5) + engAttempts.size.coerceAtMost(5) + progAttempts.size.coerceAtMost(5))
    val totalScore = aptScore + engScore + progScore
    val percentage = if (totalAnswered > 0) (totalScore.toFloat() / 15f) * 100f else 0f

    val userRank = leaderboardEntries.firstOrNull { it.userId == user?.id }?.rank ?: 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Daily Reminder In-App Notification Alert
        if (showReminderBanner && user?.notificationsEnabled == true) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reminder_banner"),
                shape = RoundedCornerShape(14.dp),
                color = BlueContainer,
                border = ButtonDefaults.outlinedButtonBorder(enabled = true)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = OnBlueContainer,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Reminder Scheduled",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnBlueContainer
                        )
                        Text(
                            text = "Your daily challenge reminder is scheduled for ${user.reminderTime}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBlueContainer
                        )
                    }
                    IconButton(
                        onClick = onDismissReminder,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = OnBlueContainer, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Student Greeting
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Good morning, ${user?.name?.split(" ")?.firstOrNull() ?: "Student"}! 👋",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ready for today's challenge?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            StreakBadge(streakDays = user?.streak ?: 1)
        }

        Spacer(modifier = Modifier.height(18.dp))

        // DAILY CHALLENGE HERO CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_challenge_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Navy900),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY CHALLENGE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            ),
                            color = BlueSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$totalAnswered / 15 Questions Completed",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (totalAnswered >= 15) GreenProgramming else Navy700
                    ) {
                        Text(
                            text = if (totalAnswered >= 15) "COMPLETED 🎉" else "TODAY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar with Segment Markers (5 Aptitude, 5 English, 5 Programming)
                val progressFraction = (totalAnswered.toFloat() / 15f).coerceIn(0f, 1f)
                val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "daily_progress")

                Column {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (totalAnswered >= 15) GreenLight else BlueSecondary,
                        trackColor = Slate800
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Aptitude (5) • English (5) • Programming (5)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate300
                        )
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BlueSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quick metrics summary inside card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Slate800.copy(alpha = 0.8f)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎯", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Today's Score", style = MaterialTheme.typography.labelSmall, color = Slate300)
                                Text("$totalScore / 15", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Slate800.copy(alpha = 0.8f)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🏆", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Current Rank", style = MaterialTheme.typography.labelSmall, color = Slate300)
                                Text("#$userRank", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = GoldStreak)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // SECTION HEADER: Today's Skills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Skills",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "3 Sectors • 15 Questions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. APTITUDE SECTOR CARD
        SectorCard(
            sector = Sector.APTITUDE,
            completedCount = aptAttempts.size.coerceAtMost(5),
            totalCount = 5,
            score = aptScore,
            onStartClick = { onStartSector(Sector.APTITUDE) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. ENGLISH COMMUNICATION SECTOR CARD
        SectorCard(
            sector = Sector.ENGLISH,
            completedCount = engAttempts.size.coerceAtMost(5),
            totalCount = 5,
            score = engScore,
            onStartClick = { onStartSector(Sector.ENGLISH) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. PROGRAMMING SECTOR CARD
        SectorCard(
            sector = Sector.PROGRAMMING,
            completedCount = progAttempts.size.coerceAtMost(5),
            totalCount = 5,
            score = progScore,
            onStartClick = { onStartSector(Sector.PROGRAMMING) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // YOUR PERFORMANCE & LEADERBOARD CTA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = GoldStreak,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Live Student Standings",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "Rank #$userRank",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, color = BluePrimary)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Compare your 15-question daily accuracy with peers across departments.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onViewLeaderboard,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("btn_view_leaderboard"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("View Leaderboard", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onViewProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("btn_view_progress"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("My Progress", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
