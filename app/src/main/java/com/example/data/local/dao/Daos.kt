package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entities.DailyAttemptEntity
import com.example.data.local.entities.DailyResultEntity
import com.example.data.local.entities.QuestionEntity
import com.example.data.local.entities.UserEntity
import com.example.data.model.Difficulty
import com.example.data.model.Sector
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun getUserByIdFlow(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET streak = :streak WHERE id = :userId")
    suspend fun updateStreak(userId: String, streak: Int)

    @Query("UPDATE users SET reminderTime = :reminderTime, notificationsEnabled = :enabled WHERE id = :userId")
    suspend fun updateReminderSettings(userId: String, reminderTime: String, enabled: Boolean)
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE category = :category ORDER BY id ASC")
    suspend fun getQuestionsByCategory(category: Sector): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY category ASC, id ASC")
    fun getAllQuestionsFlow(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE category = :category AND difficulty = :difficulty")
    suspend fun getQuestionsByCategoryAndDifficulty(category: Sector, difficulty: Difficulty): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id = :id LIMIT 1")
    suspend fun getQuestionById(id: String): QuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteQuestionById(id: String)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int
}

@Dao
interface DailyAttemptDao {
    @Query("SELECT * FROM daily_attempts WHERE userId = :userId AND dateString = :dateString")
    fun getAttemptsForUserAndDate(userId: String, dateString: String): Flow<List<DailyAttemptEntity>>

    @Query("SELECT * FROM daily_attempts WHERE userId = :userId AND dateString = :dateString AND category = :category")
    suspend fun getAttemptsForCategoryAndDate(userId: String, dateString: String, category: Sector): List<DailyAttemptEntity>

    @Query("SELECT * FROM daily_attempts WHERE userId = :userId")
    fun getAllAttemptsForUser(userId: String): Flow<List<DailyAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: DailyAttemptEntity)

    @Query("DELETE FROM daily_attempts WHERE userId = :userId AND dateString = :dateString AND category = :category")
    suspend fun clearCategoryAttempts(userId: String, dateString: String, category: Sector)
}

@Dao
interface DailyResultDao {
    @Query("SELECT * FROM daily_results WHERE id = :id LIMIT 1")
    fun getResultById(id: String): Flow<DailyResultEntity?>

    @Query("SELECT * FROM daily_results WHERE userId = :userId AND dateString = :dateString LIMIT 1")
    suspend fun getResultByUserAndDate(userId: String, dateString: String): DailyResultEntity?

    @Query("SELECT * FROM daily_results WHERE userId = :userId ORDER BY dateString DESC")
    fun getAllResultsForUser(userId: String): Flow<List<DailyResultEntity>>

    @Query("SELECT * FROM daily_results WHERE dateString = :dateString ORDER BY totalScore DESC, timeTakenSeconds ASC")
    fun getDailyResultsForDate(dateString: String): Flow<List<DailyResultEntity>>

    @Query("SELECT * FROM daily_results ORDER BY dateString DESC")
    fun getAllDailyResults(): Flow<List<DailyResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateResult(result: DailyResultEntity)
}
