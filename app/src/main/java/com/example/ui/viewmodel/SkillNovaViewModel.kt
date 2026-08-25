package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.SkillNovaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScreenDestination {
    object Landing : ScreenDestination()
    object Login : ScreenDestination()
    object Register : ScreenDestination()
    object Dashboard : ScreenDestination()
    data class SectorQuiz(val sector: Sector) : ScreenDestination()
    data class QuizResult(val result: DailyResult) : ScreenDestination()
    object Leaderboard : ScreenDestination()
    object Progress : ScreenDestination()
    object Profile : ScreenDestination()
    object Settings : ScreenDestination()
    object AdminDashboard : ScreenDestination()
}

data class QuizSessionState(
    val sector: Sector = Sector.APTITUDE,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val currentScore: Int = 0,
    val timeElapsedSeconds: Int = 0,
    val isSectorFinished: Boolean = false
)

class SkillNovaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = SkillNovaRepository(db, viewModelScope)

    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Dashboard)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    val currentUser: StateFlow<User?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allQuestions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Leaderboard filters
    private val _leaderboardTimeframe = MutableStateFlow("Today")
    val leaderboardTimeframe: StateFlow<String> = _leaderboardTimeframe.asStateFlow()

    private val _departmentFilter = MutableStateFlow("All")
    val departmentFilter: StateFlow<String> = _departmentFilter.asStateFlow()

    private val _yearFilter = MutableStateFlow("All")
    val yearFilter: StateFlow<String> = _yearFilter.asStateFlow()

    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = combine(
        _leaderboardTimeframe,
        _departmentFilter,
        _yearFilter
    ) { tf, dept, yr ->
        Triple(tf, if (dept == "All") null else dept, if (yr == "All") null else yr)
    }.flatMapLatest { (tf, dept, yr) ->
        repository.getLeaderboard(tf, dept, yr)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily Attempts & Results
    val todayAttempts: StateFlow<List<DailyAttempt>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList())
        else repository.getTodayAttemptsForUser(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayResult: StateFlow<DailyResult?> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(null)
        else repository.getTodayResultForUser(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val progressStats: StateFlow<Map<String, Any>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyMap())
        else repository.getStudentProgressStats(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Quiz Session State
    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private var timerJob: Job? = null

    // Notifications & Alert Messages
    private val _alertMessage = MutableStateFlow<String?>(null)
    val alertMessage: StateFlow<String?> = _alertMessage.asStateFlow()

    private val _showReminderBanner = MutableStateFlow(true)
    val showReminderBanner: StateFlow<Boolean> = _showReminderBanner.asStateFlow()

    fun navigateTo(destination: ScreenDestination) {
        _currentScreen.value = destination
    }

    fun dismissReminderBanner() {
        _showReminderBanner.value = false
    }

    fun setAlertMessage(msg: String?) {
        _alertMessage.value = msg
    }

    fun setLeaderboardFilter(timeframe: String? = null, dept: String? = null, year: String? = null) {
        timeframe?.let { _leaderboardTimeframe.value = it }
        dept?.let { _departmentFilter.value = it }
        year?.let { _yearFilter.value = it }
    }

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val res = repository.login(email, pass)
            res.onSuccess {
                _currentScreen.value = ScreenDestination.Dashboard
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Login failed")
            }
        }
    }

    fun register(
        name: String,
        studentId: String,
        college: String,
        dept: String,
        year: String,
        email: String,
        pass: String,
        reminderTime: String,
        notifications: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.registerUser(
                name, studentId, college, dept, year, email, pass, reminderTime, notifications
            )
            res.onSuccess {
                _currentScreen.value = ScreenDestination.Dashboard
                onSuccess()
            }.onFailure {
                onError(it.message ?: "Registration failed")
            }
        }
    }

    fun switchUser(userId: String) {
        repository.setLoggedInUser(userId)
        _currentScreen.value = ScreenDestination.Dashboard
    }

    fun logout() {
        repository.setLoggedInUser(null)
        _currentScreen.value = ScreenDestination.Landing
    }

    fun updateReminderSettings(reminderTime: String, enabled: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateReminder(user.id, reminderTime, enabled)
            _alertMessage.value = "Daily challenge reminder updated for $reminderTime!"
        }
    }

    fun updateProfile(name: String, studentId: String, college: String, dept: String, year: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateProfile(user.id, name, studentId, college, dept, year)
            _alertMessage.value = "Profile details updated successfully!"
        }
    }

    // Quiz Operations
    fun startSectorQuiz(sector: Sector) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val questions = repository.getDailyQuestionsForSector(sector)
            val pastAttempts = repository.getAttemptsForCategoryToday(user.id, sector)
            val alreadyAnsweredCount = pastAttempts.size

            _quizState.value = QuizSessionState(
                sector = sector,
                questions = questions,
                currentIndex = alreadyAnsweredCount.coerceAtMost((questions.size - 1).coerceAtLeast(0)),
                selectedOption = null,
                isSubmitted = false,
                isCorrect = false,
                currentScore = pastAttempts.count { it.isCorrect },
                timeElapsedSeconds = 0,
                isSectorFinished = alreadyAnsweredCount >= 5 && questions.isNotEmpty()
            )

            startQuizTimer()
            _currentScreen.value = ScreenDestination.SectorQuiz(sector)
        }
    }

    private fun startQuizTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _quizState.value = _quizState.value.copy(
                    timeElapsedSeconds = _quizState.value.timeElapsedSeconds + 1
                )
            }
        }
    }

    fun selectQuizOption(option: String) {
        if (_quizState.value.isSubmitted) return
        _quizState.value = _quizState.value.copy(selectedOption = option)
    }

    fun submitCurrentAnswer() {
        val state = _quizState.value
        val user = currentUser.value ?: return
        val currentQ = state.questions.getOrNull(state.currentIndex) ?: return
        val selected = state.selectedOption ?: return

        val isCorrect = selected.equals(currentQ.correctAnswer, ignoreCase = true)
        val newScore = if (isCorrect) state.currentScore + 1 else state.currentScore

        _quizState.value = state.copy(
            isSubmitted = true,
            isCorrect = isCorrect,
            currentScore = newScore
        )

        viewModelScope.launch {
            repository.recordAttempt(
                userId = user.id,
                questionId = currentQ.id,
                sector = state.sector,
                selectedOption = selected,
                isCorrect = isCorrect
            )
        }
    }

    fun nextQuizQuestion() {
        val state = _quizState.value
        val user = currentUser.value ?: return
        val nextIdx = state.currentIndex + 1

        if (nextIdx < state.questions.size && nextIdx < 5) {
            _quizState.value = state.copy(
                currentIndex = nextIdx,
                selectedOption = null,
                isSubmitted = false,
                isCorrect = false
            )
        } else {
            // Sector completed
            timerJob?.cancel()
            _quizState.value = state.copy(isSectorFinished = true)

            viewModelScope.launch {
                val totalAttempts = todayAttempts.value.size + 1
                if (totalAttempts >= 15 || hasCompletedAllSectors(user.id)) {
                    val result = repository.completeSectorAndEvaluateDaily(
                        userId = user.id,
                        timeTakenSeconds = state.timeElapsedSeconds + 300
                    )
                    _currentScreen.value = ScreenDestination.QuizResult(result)
                } else {
                    _currentScreen.value = ScreenDestination.Dashboard
                    _alertMessage.value = "${state.sector.title} completed! Great job!"
                }
            }
        }
    }

    private suspend fun hasCompletedAllSectors(userId: String): Boolean {
        val apt = repository.getAttemptsForCategoryToday(userId, Sector.APTITUDE).size
        val eng = repository.getAttemptsForCategoryToday(userId, Sector.ENGLISH).size
        val prog = repository.getAttemptsForCategoryToday(userId, Sector.PROGRAMMING).size
        return apt >= 5 && eng >= 5 && prog >= 5
    }

    // Admin Methods
    fun addAdminQuestion(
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
    ) {
        viewModelScope.launch {
            repository.addQuestion(
                category, difficulty, question, codeSnippet, optionA, optionB, optionC, optionD, correctAnswer, explanation
            )
            _alertMessage.value = "New question added successfully!"
        }
    }

    fun deleteAdminQuestion(id: String) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
            _alertMessage.value = "Question removed from question bank."
        }
    }
}
