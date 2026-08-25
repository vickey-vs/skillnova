package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.GreenProgramming
import com.example.ui.theme.OrangeEnglish

enum class Sector(
    val title: String,
    val shortName: String,
    val primaryColor: Color,
    val description: String,
    val iconResName: String
) {
    APTITUDE(
        title = "Aptitude",
        shortName = "Aptitude",
        primaryColor = BluePrimary,
        description = "Quantitative, logical reasoning, and data interpretation skills.",
        iconResName = "ic_sector_aptitude"
    ),
    ENGLISH(
        title = "English Communication",
        shortName = "English",
        primaryColor = OrangeEnglish,
        description = "Grammar, vocabulary, verbal reasoning, and comprehension.",
        iconResName = "ic_sector_english"
    ),
    PROGRAMMING(
        title = "Programming",
        shortName = "Programming",
        primaryColor = GreenProgramming,
        description = "Python, C++, Java, Data Structures, OOP, and SQL concepts.",
        iconResName = "ic_sector_programming"
    )
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

data class User(
    val id: String,
    val name: String,
    val studentId: String,
    val college: String,
    val department: String,
    val year: String,
    val email: String,
    val reminderTime: String = "07:00 PM",
    val notificationsEnabled: Boolean = true,
    val streak: Int = 1,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class Question(
    val id: String,
    val category: Sector,
    val difficulty: Difficulty,
    val question: String,
    val codeSnippet: String? = null,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C", "D"
    val explanation: String,
    val isCustom: Boolean = false
)

data class DailyAttempt(
    val id: String,
    val userId: String,
    val dateString: String,
    val questionId: String,
    val category: Sector,
    val selectedOption: String,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class DailyResult(
    val id: String,
    val userId: String,
    val dateString: String,
    val aptitudeScore: Int,
    val englishScore: Int,
    val programmingScore: Int,
    val totalScore: Int,
    val percentage: Float,
    val timeTakenSeconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

data class LeaderboardEntry(
    val rank: Int,
    val userId: String,
    val name: String,
    val department: String,
    val year: String,
    val score: Int,
    val maxScore: Int,
    val percentage: Float,
    val streak: Int,
    val isCurrentUser: Boolean = false
)

data class SectorProgress(
    val sector: Sector,
    val attempted: Int,
    val correct: Int,
    val percentage: Float
)
