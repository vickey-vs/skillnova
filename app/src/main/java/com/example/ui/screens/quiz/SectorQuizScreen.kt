package com.example.ui.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Sector
import com.example.ui.theme.*
import com.example.ui.viewmodel.QuizSessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectorQuizScreen(
    quizState: QuizSessionState,
    onOptionSelected: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val totalSectorQuestions = 5
    val currentQuestionIndex = quizState.currentIndex
    val currentQuestion = quizState.questions.getOrNull(currentQuestionIndex)

    val sector = quizState.sector
    val iconRes = when (sector) {
        Sector.APTITUDE -> R.drawable.ic_sector_aptitude
        Sector.ENGLISH -> R.drawable.ic_sector_english
        Sector.PROGRAMMING -> R.drawable.ic_sector_programming
    }

    val sectorColor = sector.primaryColor

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = sector.title,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sector.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Timer pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = sectorColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val mins = quizState.timeElapsedSeconds / 60
                            val secs = quizState.timeElapsedSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        if (currentQuestion == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = sectorColor)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Category & Question Counter Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentQuestionIndex + 1} of $totalSectorQuestions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = sectorColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = currentQuestion.difficulty.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = sectorColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Progress Bar
                val progressFrac = ((currentQuestionIndex + 1).toFloat() / totalSectorQuestions.toFloat()).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = sectorColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Question Prompt Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // If code snippet exists (e.g. for programming questions)
                        if (!currentQuestion.codeSnippet.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Slate900,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentQuestion.codeSnippet,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = GreenLight,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4 MCQ Options
                val options = listOf(
                    Triple("A", currentQuestion.optionA, "option_a"),
                    Triple("B", currentQuestion.optionB, "option_b"),
                    Triple("C", currentQuestion.optionC, "option_c"),
                    Triple("D", currentQuestion.optionD, "option_d")
                )

                options.forEach { (key, text, testTag) ->
                    QuizOptionItem(
                        optionKey = key,
                        optionText = text,
                        isSelected = quizState.selectedOption == key,
                        isSubmitted = quizState.isSubmitted,
                        isCorrectAnswer = currentQuestion.correctAnswer.equals(key, ignoreCase = true),
                        sectorColor = sectorColor,
                        testTag = testTag,
                        onClick = {
                            if (!quizState.isSubmitted) {
                                onOptionSelected(key)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Feedback & Explanation Banner
                if (quizState.isSubmitted) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_explanation_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (quizState.isCorrect) GreenContainer else Color(0xFFFFE4E6)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (quizState.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (quizState.isCorrect) OnGreenContainer else Color(0xFFE11D48),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (quizState.isCorrect) "Correct! +1 Mark" else "Incorrect",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = if (quizState.isCorrect) OnGreenContainer else Color(0xFF9F1239)
                                    )
                                }

                                if (!quizState.isCorrect) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Correct Answer: Option ${currentQuestion.correctAnswer}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF9F1239)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Explanation:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (quizState.isCorrect) OnGreenContainer else Color(0xFF881337)
                                )
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (quizState.isCorrect) OnGreenContainer else Color(0xFF881337)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Action Button: Submit Answer or Next Question
                if (!quizState.isSubmitted) {
                    Button(
                        onClick = onSubmitAnswer,
                        enabled = quizState.selectedOption != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_submit_answer"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = sectorColor)
                    ) {
                        Text(
                            text = "Submit Answer",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_next_question"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = sectorColor)
                    ) {
                        Text(
                            text = if (currentQuestionIndex + 1 >= totalSectorQuestions) "Finish ${sector.shortName}" else "Next Question",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun QuizOptionItem(
    optionKey: String,
    optionText: String,
    isSelected: Boolean,
    isSubmitted: Boolean,
    isCorrectAnswer: Boolean,
    sectorColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val (containerBg, borderBrush, textColor) = when {
        isSubmitted && isCorrectAnswer -> Triple(
            GreenContainer,
            GreenProgramming,
            OnGreenContainer
        )
        isSubmitted && isSelected && !isCorrectAnswer -> Triple(
            Color(0xFFFFE4E6),
            Color(0xFFE11D48),
            Color(0xFF9F1239)
        )
        isSelected -> Triple(
            sectorColor.copy(alpha = 0.12f),
            sectorColor,
            sectorColor
        )
        else -> Triple(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            MaterialTheme.colorScheme.onSurface
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isSubmitted) { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = containerBg,
        border = BorderStroke(if (isSelected || (isSubmitted && isCorrectAnswer)) 2.dp else 1.dp, borderBrush)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Option Key Badge (A, B, C, D)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isSubmitted && isCorrectAnswer -> GreenProgramming
                            isSubmitted && isSelected && !isCorrectAnswer -> Color(0xFFE11D48)
                            isSelected -> sectorColor
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionKey,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = if (isSelected || isSubmitted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                ),
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            if (isSubmitted && isCorrectAnswer) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Correct",
                    tint = GreenProgramming,
                    modifier = Modifier.size(20.dp)
                )
            } else if (isSubmitted && isSelected && !isCorrectAnswer) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Incorrect",
                    tint = Color(0xFFE11D48),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
