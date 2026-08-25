package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.InitialSeedData
import com.example.data.local.entities.DailyAttemptEntity
import com.example.data.local.entities.DailyResultEntity
import com.example.data.local.entities.QuestionEntity
import com.example.data.local.entities.UserEntity
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class SkillNovaRepository(
    private val db: AppDatabase,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val userDao = db.userDao()
    private val questionDao = db.questionDao()
    private val attemptDao = db.dailyAttemptDao()
    private val resultDao = db.dailyResultDao()

    private val _currentUserId = MutableStateFlow<String?>("user_demo_1")
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    val currentUser: Flow<User?> = _currentUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(null)
        else userDao.getUserByIdFlow(userId).map { entity -> entity?.toUser() }
    }

    val allQuestions: Flow<List<Question>> = questionDao.getAllQuestionsFlow().map { list ->
        list.map { it.toQuestion() }
    }

    val allUsers: Flow<List<User>> = userDao.getAllUsersFlow().map { list ->
        list.map { it.toUser() }
    }

    init {
        scope.launch {
            seedDatabaseIfEmpty()
        }
    }

    private suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val count = questionDao.getQuestionCount()
        if (count == 0) {
            questionDao.insertQuestions(InitialSeedData.initialQuestions)
            for (user in InitialSeedData.initialUsers) {
                userDao.insertUser(user)
            }
            val today = InitialSeedData.getTodayDateString()
            for (res in InitialSeedData.getInitialDailyResults(today)) {
                resultDao.insertOrUpdateResult(res)
            }
        }
    }

    fun setLoggedInUser(userId: String?) {
        _currentUserId.value = userId
    }

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        val user = userDao.getUserByEmail(email.trim().lowercase())
        if (user != null && user.passwordHash == password) {
            _currentUserId.value = user.id
            Result.success(user.toUser())
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    suspend fun registerUser(
        name: String,
        studentId: String,
        college: String,
        department: String,
        year: String,
        email: String,
        password: String,
        reminderTime: String,
        notificationsEnabled: Boolean
    ): Result<User> = withContext(Dispatchers.IO) {
        val existing = userDao.getUserByEmail(email.trim().lowercase())
        if (existing != null) {
            return@withContext Result.failure(Exception("An account with this email already exists"))
        }

        val newUser = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            studentId = studentId.trim().uppercase(),
            college = college.trim(),
            department = department.trim(),
            year = year.trim(),
            email = email.trim().lowercase(),
            passwordHash = password,
            reminderTime = reminderTime,
            notificationsEnabled = notificationsEnabled,
            streak = 1,
            isAdmin = email.contains("admin"),
            createdAt = System.currentTimeMillis()
        )
        userDao.insertUser(newUser)
        _currentUserId.value = newUser.id
        Result.success(newUser.toUser())
    }

    suspend fun updateReminder(userId: String, reminderTime: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        userDao.updateReminderSettings(userId, reminderTime, enabled)
    }

    suspend fun updateProfile(
        userId: String,
        name: String,
        studentId: String,
        college: String,
        department: String,
        year: String
    ) = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext
        val updated = user.copy(
            name = name.trim(),
            studentId = studentId.trim(),
            college = college.trim(),
            department = department.trim(),
            year = year.trim()
        )
        userDao.updateUser(updated)
    }

    // Daily Questions Logic: 5 questions for sector
    suspend fun getDailyQuestionsForSector(sector: Sector): List<Question> = withContext(Dispatchers.IO) {
        val allSector = questionDao.getQuestionsByCategory(sector)
        if (allSector.size <= 5) {
            allSector.map { it.toQuestion() }
        } else {
            allSector.take(5).map { it.toQuestion() }
        }
    }

    fun getTodayAttemptsForUser(userId: String): Flow<List<DailyAttempt>> {
        val today = InitialSeedData.getTodayDateString()
        return attemptDao.getAttemptsForUserAndDate(userId, today).map { list ->
            list.map { it.toDailyAttempt() }
        }
    }

    suspend fun getAttemptsForCategoryToday(userId: String, sector: Sector): List<DailyAttempt> = withContext(Dispatchers.IO) {
        val today = InitialSeedData.getTodayDateString()
        attemptDao.getAttemptsForCategoryAndDate(userId, today, sector).map { it.toDailyAttempt() }
    }

    suspend fun recordAttempt(
        userId: String,
        questionId: String,
        sector: Sector,
        selectedOption: String,
        isCorrect: Boolean
    ) = withContext(Dispatchers.IO) {
        val today = InitialSeedData.getTodayDateString()
        val attempt = DailyAttemptEntity(
            userId = userId,
            dateString = today,
            questionId = questionId,
            category = sector,
            selectedOption = selectedOption,
            isCorrect = isCorrect,
            timestamp = System.currentTimeMillis()
        )
        attemptDao.insertAttempt(attempt)
    }

    fun getTodayResultForUser(userId: String): Flow<DailyResult?> {
        val today = InitialSeedData.getTodayDateString()
        val id = "${userId}_$today"
        return resultDao.getResultById(id).map { it?.toDailyResult() }
    }

    suspend fun completeSectorAndEvaluateDaily(
        userId: String,
        timeTakenSeconds: Int
    ): DailyResult = withContext(Dispatchers.IO) {
        val today = InitialSeedData.getTodayDateString()
        val aptAttempts = attemptDao.getAttemptsForCategoryAndDate(userId, today, Sector.APTITUDE)
        val engAttempts = attemptDao.getAttemptsForCategoryAndDate(userId, today, Sector.ENGLISH)
        val progAttempts = attemptDao.getAttemptsForCategoryAndDate(userId, today, Sector.PROGRAMMING)

        val aptScore = aptAttempts.count { it.isCorrect }
        val engScore = engAttempts.count { it.isCorrect }
        val progScore = progAttempts.count { it.isCorrect }
        val total = aptScore + engScore + progScore
        val pct = (total.toFloat() / 15f) * 100f

        val resultEntity = DailyResultEntity(
            id = "${userId}_$today",
            userId = userId,
            dateString = today,
            aptitudeScore = aptScore,
            englishScore = engScore,
            programmingScore = progScore,
            totalScore = total,
            percentage = pct,
            timeTakenSeconds = timeTakenSeconds,
            completedAt = System.currentTimeMillis()
        )
        resultDao.insertOrUpdateResult(resultEntity)

        // Increment streak if not already incremented today
        val user = userDao.getUserById(userId)
        if (user != null) {
            val newStreak = user.streak + 1
            userDao.updateStreak(userId, newStreak)
        }

        resultEntity.toDailyResult()
    }

    fun getLeaderboard(
        timeframe: String = "Today",
        departmentFilter: String? = null,
        yearFilter: String? = null
    ): Flow<List<LeaderboardEntry>> {
        val today = InitialSeedData.getTodayDateString()
        return combine(
            userDao.getAllUsersFlow(),
            resultDao.getAllDailyResults(),
            _currentUserId
        ) { users, results, currentUid ->
            val userMap = users.associateBy { it.id }

            // Group or filter based on timeframe
            val scoreMap = mutableMapOf<String, Int>()
            val maxScoreMap = mutableMapOf<String, Int>()

            if (timeframe == "Today") {
                val todayResults = results.filter { it.dateString == today }
                for (r in todayResults) {
                    scoreMap[r.userId] = r.totalScore
                    maxScoreMap[r.userId] = 15
                }
            } else {
                for (r in results) {
                    scoreMap[r.userId] = (scoreMap[r.userId] ?: 0) + r.totalScore
                    maxScoreMap[r.userId] = (maxScoreMap[r.userId] ?: 0) + 15
                }
            }

            val entries = users.mapNotNull { u ->
                val score = scoreMap[u.id] ?: if (timeframe == "Today") 0 else (u.streak * 12)
                val maxScore = maxScoreMap[u.id] ?: if (timeframe == "Today") 15 else (u.streak * 15).coerceAtLeast(15)
                val pct = if (maxScore > 0) (score.toFloat() / maxScore.toFloat()) * 100f else 0f

                if (departmentFilter != null && departmentFilter != "All" && u.department != departmentFilter) {
                    return@mapNotNull null
                }
                if (yearFilter != null && yearFilter != "All" && u.year != yearFilter) {
                    return@mapNotNull null
                }

                LeaderboardEntry(
                    rank = 0,
                    userId = u.id,
                    name = u.name,
                    department = u.department,
                    year = u.year,
                    score = score,
                    maxScore = maxScore,
                    percentage = pct,
                    streak = u.streak,
                    isCurrentUser = u.id == currentUid
                )
            }.sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.streak })

            entries.mapIndexed { index, entry ->
                entry.copy(rank = index + 1)
            }
        }
    }

    fun getStudentProgressStats(userId: String): Flow<Map<String, Any>> {
        return combine(
            attemptDao.getAllAttemptsForUser(userId),
            resultDao.getAllResultsForUser(userId),
            userDao.getUserByIdFlow(userId)
        ) { attempts, results, userEntity ->
            val totalAttempts = attempts.size
            val correctAnswers = attempts.count { it.isCorrect }
            val incorrectAnswers = totalAttempts - correctAnswers
            val avgPercentage = if (results.isNotEmpty()) {
                results.map { it.percentage }.average().toFloat()
            } else 0f

            val bestScore = results.maxOfOrNull { it.totalScore } ?: 0

            val aptAttempts = attempts.filter { it.category == Sector.APTITUDE }
            val engAttempts = attempts.filter { it.category == Sector.ENGLISH }
            val progAttempts = attempts.filter { it.category == Sector.PROGRAMMING }

            val aptPct = if (aptAttempts.isNotEmpty()) (aptAttempts.count { it.isCorrect }.toFloat() / aptAttempts.size.toFloat()) * 100f else 0f
            val engPct = if (engAttempts.isNotEmpty()) (engAttempts.count { it.isCorrect }.toFloat() / engAttempts.size.toFloat()) * 100f else 0f
            val progPct = if (progAttempts.isNotEmpty()) (progAttempts.count { it.isCorrect }.toFloat() / progAttempts.size.toFloat()) * 100f else 0f

            mapOf(
                "totalAttempts" to totalAttempts,
                "correctAnswers" to correctAnswers,
                "incorrectAnswers" to incorrectAnswers,
                "avgPercentage" to avgPercentage,
                "bestScore" to bestScore,
                "streak" to (userEntity?.streak ?: 1),
                "aptitudePct" to aptPct,
                "englishPct" to engPct,
                "programmingPct" to progPct,
                "resultsCount" to results.size
            )
        }
    }

    // Admin Operations
    suspend fun addQuestion(
        category: Sector,
        difficulty: Difficulty,
        question: String,
        codeSnippet: String?,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctAnswer: String,
        explanation: String
    ) = withContext(Dispatchers.IO) {
        val q = QuestionEntity(
            id = "q_custom_${UUID.randomUUID().toString().take(6)}",
            category = category,
            difficulty = difficulty,
            question = question.trim(),
            codeSnippet = codeSnippet?.takeIf { it.isNotBlank() },
            optionA = optionA.trim(),
            optionB = optionB.trim(),
            optionC = optionC.trim(),
            optionD = optionD.trim(),
            correctAnswer = correctAnswer.trim().uppercase(),
            explanation = explanation.trim(),
            isCustom = true
        )
        questionDao.insertQuestion(q)
    }

    suspend fun updateQuestion(question: Question) = withContext(Dispatchers.IO) {
        val entity = QuestionEntity(
            id = question.id,
            category = question.category,
            difficulty = question.difficulty,
            question = question.question,
            codeSnippet = question.codeSnippet,
            optionA = question.optionA,
            optionB = question.optionB,
            optionC = question.optionC,
            optionD = question.optionD,
            correctAnswer = question.correctAnswer,
            explanation = question.explanation,
            isCustom = question.isCustom
        )
        questionDao.updateQuestion(entity)
    }

    suspend fun deleteQuestion(id: String) = withContext(Dispatchers.IO) {
        questionDao.deleteQuestionById(id)
    }

    // Mappers
    private fun UserEntity.toUser() = User(
        id = id,
        name = name,
        studentId = studentId,
        college = college,
        department = department,
        year = year,
        email = email,
        reminderTime = reminderTime,
        notificationsEnabled = notificationsEnabled,
        streak = streak,
        isAdmin = isAdmin,
        createdAt = createdAt
    )

    private fun QuestionEntity.toQuestion() = Question(
        id = id,
        category = category,
        difficulty = difficulty,
        question = question,
        codeSnippet = codeSnippet,
        optionA = optionA,
        optionB = optionB,
        optionC = optionC,
        optionD = optionD,
        correctAnswer = correctAnswer,
        explanation = explanation,
        isCustom = isCustom
    )

    private fun DailyAttemptEntity.toDailyAttempt() = DailyAttempt(
        id = id.toString(),
        userId = userId,
        dateString = dateString,
        questionId = questionId,
        category = category,
        selectedOption = selectedOption,
        isCorrect = isCorrect,
        timestamp = timestamp
    )

    private fun DailyResultEntity.toDailyResult() = DailyResult(
        id = id,
        userId = userId,
        dateString = dateString,
        aptitudeScore = aptitudeScore,
        englishScore = englishScore,
        programmingScore = programmingScore,
        totalScore = totalScore,
        percentage = percentage,
        timeTakenSeconds = timeTakenSeconds,
        completedAt = completedAt
    )
}
