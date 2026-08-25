package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Difficulty
import com.example.data.model.Sector

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val studentId: String,
    val college: String,
    val department: String,
    val year: String,
    val email: String,
    val passwordHash: String,
    val reminderTime: String,
    val notificationsEnabled: Boolean,
    val streak: Int,
    val isAdmin: Boolean,
    val createdAt: Long
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val category: Sector,
    val difficulty: Difficulty,
    val question: String,
    val codeSnippet: String?,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String,
    val explanation: String,
    val isCustom: Boolean
)

@Entity(tableName = "daily_attempts")
data class DailyAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val dateString: String,
    val questionId: String,
    val category: Sector,
    val selectedOption: String,
    val isCorrect: Boolean,
    val timestamp: Long
)

@Entity(tableName = "daily_results")
data class DailyResultEntity(
    @PrimaryKey val id: String, // formatted as "userId_dateString"
    val userId: String,
    val dateString: String,
    val aptitudeScore: Int,
    val englishScore: Int,
    val programmingScore: Int,
    val totalScore: Int,
    val percentage: Float,
    val timeTakenSeconds: Int,
    val completedAt: Long
)
