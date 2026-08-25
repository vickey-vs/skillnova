package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Sector
import com.example.ui.components.SkillNovaBottomBar
import com.example.ui.components.SkillNovaTopBar
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.landing.LandingScreen
import com.example.ui.screens.leaderboard.LeaderboardScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.quiz.QuizResultScreen
import com.example.ui.screens.quiz.SectorQuizScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.SkillNovaTheme
import com.example.ui.viewmodel.ScreenDestination
import com.example.ui.viewmodel.SkillNovaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillNovaTheme {
                SkillNovaApp()
            }
        }
    }
}

@Composable
fun SkillNovaApp(
    viewModel: SkillNovaViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    val todayAttempts by viewModel.todayAttempts.collectAsStateWithLifecycle()
    val todayResult by viewModel.todayResult.collectAsStateWithLifecycle()
    val leaderboardEntries by viewModel.leaderboardEntries.collectAsStateWithLifecycle()
    val leaderboardTimeframe by viewModel.leaderboardTimeframe.collectAsStateWithLifecycle()
    val departmentFilter by viewModel.departmentFilter.collectAsStateWithLifecycle()
    val yearFilter by viewModel.yearFilter.collectAsStateWithLifecycle()
    val progressStats by viewModel.progressStats.collectAsStateWithLifecycle()

    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val alertMessage by viewModel.alertMessage.collectAsStateWithLifecycle()
    val showReminderBanner by viewModel.showReminderBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(alertMessage) {
        alertMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.setAlertMessage(null)
        }
    }

    val showBottomBar = currentScreen is ScreenDestination.Dashboard ||
            currentScreen is ScreenDestination.Leaderboard ||
            currentScreen is ScreenDestination.Progress ||
            currentScreen is ScreenDestination.Profile

    val showTopBar = currentScreen is ScreenDestination.Dashboard ||
            currentScreen is ScreenDestination.Leaderboard ||
            currentScreen is ScreenDestination.Progress ||
            currentScreen is ScreenDestination.Profile

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (showTopBar) {
                SkillNovaTopBar(
                    currentUser = currentUser,
                    onProfileClick = { viewModel.navigateTo(ScreenDestination.Profile) },
                    onSettingsClick = { viewModel.navigateTo(ScreenDestination.Settings) },
                    onAdminClick = { viewModel.navigateTo(ScreenDestination.AdminDashboard) },
                    onNotificationClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Daily challenge reminder is scheduled for ${currentUser?.reminderTime ?: "07:00 PM"}."
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                SkillNovaBottomBar(
                    currentScreen = currentScreen,
                    onNavigate = { destination -> viewModel.navigateTo(destination) }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = if (showTopBar) WindowInsets.waterfall else WindowInsets.safeDrawing
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val screen = currentScreen) {
                is ScreenDestination.Landing -> {
                    LandingScreen(
                        onGetStartedClick = { viewModel.navigateTo(ScreenDestination.Register) },
                        onLoginClick = { viewModel.navigateTo(ScreenDestination.Login) },
                        onDemoLoginClick = { viewModel.switchUser("user_demo_1") }
                    )
                }

                is ScreenDestination.Login -> {
                    LoginScreen(
                        onBack = { viewModel.navigateTo(ScreenDestination.Landing) },
                        onNavigateToRegister = { viewModel.navigateTo(ScreenDestination.Register) },
                        onLoginSubmit = { email, pass ->
                            viewModel.login(
                                email, pass,
                                onSuccess = { viewModel.navigateTo(ScreenDestination.Dashboard) },
                                onError = { viewModel.setAlertMessage(it) }
                            )
                        },
                        onQuickDemoLogin = { email, pass ->
                            viewModel.login(
                                email, pass,
                                onSuccess = { viewModel.navigateTo(ScreenDestination.Dashboard) },
                                onError = { viewModel.setAlertMessage(it) }
                            )
                        }
                    )
                }

                is ScreenDestination.Register -> {
                    RegisterScreen(
                        onBack = { viewModel.navigateTo(ScreenDestination.Landing) },
                        onNavigateToLogin = { viewModel.navigateTo(ScreenDestination.Login) },
                        onRegisterSubmit = { name, studentId, college, dept, year, email, pass, reminderTime, notifs ->
                            viewModel.register(
                                name, studentId, college, dept, year, email, pass, reminderTime, notifs,
                                onSuccess = { viewModel.navigateTo(ScreenDestination.Dashboard) },
                                onError = { viewModel.setAlertMessage(it) }
                            )
                        }
                    )
                }

                is ScreenDestination.Dashboard -> {
                    DashboardScreen(
                        user = currentUser,
                        todayAttempts = todayAttempts,
                        todayResult = todayResult,
                        leaderboardEntries = leaderboardEntries,
                        showReminderBanner = showReminderBanner,
                        onDismissReminder = { viewModel.dismissReminderBanner() },
                        onStartSector = { sector -> viewModel.startSectorQuiz(sector) },
                        onViewLeaderboard = { viewModel.navigateTo(ScreenDestination.Leaderboard) },
                        onViewProgress = { viewModel.navigateTo(ScreenDestination.Progress) },
                        onConfigureReminder = { viewModel.navigateTo(ScreenDestination.Settings) }
                    )
                }

                is ScreenDestination.SectorQuiz -> {
                    SectorQuizScreen(
                        quizState = quizState,
                        onOptionSelected = { option -> viewModel.selectQuizOption(option) },
                        onSubmitAnswer = { viewModel.submitCurrentAnswer() },
                        onNextQuestion = { viewModel.nextQuizQuestion() },
                        onBack = { viewModel.navigateTo(ScreenDestination.Dashboard) }
                    )
                }

                is ScreenDestination.QuizResult -> {
                    QuizResultScreen(
                        user = currentUser,
                        result = screen.result,
                        onViewLeaderboard = { viewModel.navigateTo(ScreenDestination.Leaderboard) },
                        onViewProgress = { viewModel.navigateTo(ScreenDestination.Progress) },
                        onBackToDashboard = { viewModel.navigateTo(ScreenDestination.Dashboard) }
                    )
                }

                is ScreenDestination.Leaderboard -> {
                    LeaderboardScreen(
                        entries = leaderboardEntries,
                        selectedTimeframe = leaderboardTimeframe,
                        selectedDepartment = departmentFilter,
                        selectedYear = yearFilter,
                        onFilterChange = { tf, dept, yr ->
                            viewModel.setLeaderboardFilter(tf, dept, yr)
                        }
                    )
                }

                is ScreenDestination.Progress -> {
                    ProgressScreen(
                        user = currentUser,
                        stats = progressStats
                    )
                }

                is ScreenDestination.Profile -> {
                    ProfileScreen(
                        user = currentUser,
                        allUsers = allUsers,
                        onUpdateProfile = { name, sid, college, dept, year ->
                            viewModel.updateProfile(name, sid, college, dept, year)
                        },
                        onNavigateToSettings = { viewModel.navigateTo(ScreenDestination.Settings) },
                        onSwitchUser = { uid -> viewModel.switchUser(uid) },
                        onLogout = { viewModel.logout() }
                    )
                }

                is ScreenDestination.Settings -> {
                    SettingsScreen(
                        user = currentUser,
                        onBack = { viewModel.navigateTo(ScreenDestination.Dashboard) },
                        onSaveReminderSettings = { time, enabled ->
                            viewModel.updateReminderSettings(time, enabled)
                        }
                    )
                }

                is ScreenDestination.AdminDashboard -> {
                    AdminDashboardScreen(
                        currentUser = currentUser,
                        allQuestions = allQuestions,
                        allUsers = allUsers,
                        onBack = { viewModel.navigateTo(ScreenDestination.Dashboard) },
                        onAddQuestion = { cat, diff, quest, snippet, a, b, c, d, correct, expl ->
                            viewModel.addAdminQuestion(cat, diff, quest, snippet, a, b, c, d, correct, expl)
                        },
                        onDeleteQuestion = { qid -> viewModel.deleteAdminQuestion(qid) }
                    )
                }
            }
        }
    }
}
