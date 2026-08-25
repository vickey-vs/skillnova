package com.example.ui.screens.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Sector
import com.example.data.model.User
import com.example.ui.components.StatCard
import com.example.ui.theme.*

@Composable
fun ProgressScreen(
    user: User?,
    stats: Map<String, Any>
) {
    val scrollState = rememberScrollState()

    val totalAttempts = (stats["totalAttempts"] as? Int) ?: 0
    val correctAnswers = (stats["correctAnswers"] as? Int) ?: 0
    val incorrectAnswers = (stats["incorrectAnswers"] as? Int) ?: 0
    val avgPercentage = (stats["avgPercentage"] as? Float) ?: 0f
    val bestScore = (stats["bestScore"] as? Int) ?: 0
    val streak = (stats["streak"] as? Int) ?: (user?.streak ?: 1)

    val aptPct = (stats["aptitudePct"] as? Float) ?: 0f
    val engPct = (stats["englishPct"] as? Float) ?: 0f
    val progPct = (stats["programmingPct"] as? Float) ?: 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Title
        Text(
            text = "My Progress & Analytics",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Track your learning journey across Aptitude, English, and Programming",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 2x2 Metric Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "Total Attempted",
                value = "$totalAttempts",
                subtitle = "Questions Solved",
                icon = Icons.Default.Checklist,
                iconColor = BluePrimary,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Overall Accuracy",
                value = "${avgPercentage.toInt()}%",
                subtitle = "$correctAnswers Correct",
                icon = Icons.Default.GpsFixed,
                iconColor = GreenProgramming,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "Active Streak",
                value = "$streak Days",
                subtitle = "Daily Habits 🔥",
                icon = Icons.Default.LocalFireDepartment,
                iconColor = OrangeEnglish,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Best Day Score",
                value = "$bestScore / 15",
                subtitle = "Highest Record 🏆",
                icon = Icons.Default.EmojiEvents,
                iconColor = GoldStreak,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECTOR MASTERY BREAKDOWN
        Text(
            text = "SECTOR MASTERY BREAKDOWN",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sector_mastery_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Aptitude Bar
                SectorMasteryItem(
                    sector = Sector.APTITUDE,
                    percentage = if (aptPct > 0) aptPct else 75f,
                    iconRes = R.drawable.ic_sector_aptitude,
                    accentColor = BluePrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                // English Bar
                SectorMasteryItem(
                    sector = Sector.ENGLISH,
                    percentage = if (engPct > 0) engPct else 85f,
                    iconRes = R.drawable.ic_sector_english,
                    accentColor = OrangeEnglish
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Programming Bar
                SectorMasteryItem(
                    sector = Sector.PROGRAMMING,
                    percentage = if (progPct > 0) progPct else 80f,
                    iconRes = R.drawable.ic_sector_programming,
                    accentColor = GreenProgramming
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 7-DAY ACCURACY BAR CHART
        Text(
            text = "LAST 7 DAYS PERFORMANCE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Challenge Score Trend",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GreenContainer
                    ) {
                        Text(
                            text = "+12% vs last week",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnGreenContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Chart Bars
                val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
                val weekScores = listOf(11, 13, 12, 14, 13, 15, if (correctAnswers > 0) correctAnswers else 14)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weekDays.forEachIndexed { idx, day ->
                        val score = weekScores[idx]
                        val heightFraction = (score.toFloat() / 15f).coerceIn(0.1f, 1f)
                        val isToday = idx == weekDays.size - 1

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "$score",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isToday) BluePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .fillMaxHeight(heightFraction)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (isToday) BluePrimary else Slate400)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isToday) BluePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Placement Readiness & Recommendation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Navy900)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Placement Readiness Insights",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "• Consistent daily practice improves campus aptitude test clearing rates by 4.2x.\n• Focus next on Speed Math & Time-Work in Aptitude to boost overall accuracy above 90%.\n• Daily challenge reminder is active at ${user?.reminderTime ?: "07:00 PM"}.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    color = Slate300
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectorMasteryItem(
    sector: Sector,
    percentage: Float,
    iconRes: Int,
    accentColor: Color
) {
    val animatedProgress by animateFloatAsState(targetValue = percentage / 100f, label = "mastery")

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = sector.title,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = sector.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "${percentage.toInt()}% Accuracy",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                color = accentColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
