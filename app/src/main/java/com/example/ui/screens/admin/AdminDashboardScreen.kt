package com.example.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Difficulty
import com.example.data.model.Question
import com.example.data.model.Sector
import com.example.data.model.User
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    currentUser: User?,
    allQuestions: List<Question>,
    allUsers: List<User>,
    onBack: () -> Unit,
    onAddQuestion: (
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
    ) -> Unit,
    onDeleteQuestion: (String) -> Unit
) {
    var selectedSectorFilter by remember { mutableStateOf<Sector?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredQuestions = if (selectedSectorFilter == null) {
        allQuestions
    } else {
        allQuestions.filter { it.category == selectedSectorFilter }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = OrangeEnglish,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Faculty Admin Portal", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BluePrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_question")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Question")
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Platform Stats Overview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = BlueContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Bank", style = MaterialTheme.typography.labelSmall, color = OnBlueContainer)
                        Text("${allQuestions.size}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = OnBlueContainer)
                        Text("Questions", style = MaterialTheme.typography.labelSmall, color = OnBlueContainer)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = GreenContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Registered", style = MaterialTheme.typography.labelSmall, color = OnGreenContainer)
                        Text("${allUsers.size}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = OnGreenContainer)
                        Text("Students", style = MaterialTheme.typography.labelSmall, color = OnGreenContainer)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = OrangeContainer.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Daily Flow", style = MaterialTheme.typography.labelSmall, color = OnOrangeContainer)
                        Text("15 MCQs", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = OnOrangeContainer)
                        Text("3 Sectors", style = MaterialTheme.typography.labelSmall, color = OnOrangeContainer)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sector Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSectorFilter == null,
                    onClick = { selectedSectorFilter = null },
                    label = { Text("All (${allQuestions.size})") }
                )
                FilterChip(
                    selected = selectedSectorFilter == Sector.APTITUDE,
                    onClick = { selectedSectorFilter = Sector.APTITUDE },
                    label = { Text("Aptitude (${allQuestions.count { it.category == Sector.APTITUDE }})") }
                )
                FilterChip(
                    selected = selectedSectorFilter == Sector.ENGLISH,
                    onClick = { selectedSectorFilter = Sector.ENGLISH },
                    label = { Text("English (${allQuestions.count { it.category == Sector.ENGLISH }})") }
                )
                FilterChip(
                    selected = selectedSectorFilter == Sector.PROGRAMMING,
                    onClick = { selectedSectorFilter = Sector.PROGRAMMING },
                    label = { Text("Program (${allQuestions.count { it.category == Sector.PROGRAMMING }})") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Question List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredQuestions) { q ->
                    AdminQuestionItem(
                        question = q,
                        onDelete = { onDeleteQuestion(q.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    // Add Question Dialog
    if (showAddDialog) {
        AddQuestionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { cat, diff, quest, snippet, a, b, c, d, correct, expl ->
                onAddQuestion(cat, diff, quest, snippet, a, b, c, d, correct, expl)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AdminQuestionItem(
    question: Question,
    onDelete: () -> Unit
) {
    val sectorColor = question.category.primaryColor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = sectorColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = question.category.shortName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = sectorColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = question.difficulty.name,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Delete Question",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = question.question,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            if (!question.codeSnippet.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Slate900,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.codeSnippet,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = GreenLight,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Options Preview
            Text(
                text = "A: ${question.optionA} | B: ${question.optionB}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "C: ${question.optionC} | D: ${question.optionD}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = GreenContainer
            ) {
                Text(
                    text = "Correct Answer: Option ${question.correctAnswer}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnGreenContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddQuestionDialog(
    onDismiss: () -> Unit,
    onAdd: (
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
    ) -> Unit
) {
    var category by remember { mutableStateOf(Sector.APTITUDE) }
    var difficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var questionText by remember { mutableStateOf("") }
    var codeSnippet by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctAnswer by remember { mutableStateOf("A") }
    var explanation by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Question to Bank", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sector Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Sector.values().forEach { sec ->
                        FilterChip(
                            selected = category == sec,
                            onClick = { category = sec },
                            label = { Text(sec.shortName, fontSize = 11.sp) }
                        )
                    }
                }

                // Difficulty Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Difficulty.values().forEach { diff ->
                        FilterChip(
                            selected = difficulty == diff,
                            onClick = { difficulty = diff },
                            label = { Text(diff.name, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Question Prompt") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (category == Sector.PROGRAMMING) {
                    OutlinedTextField(
                        value = codeSnippet,
                        onValueChange = { codeSnippet = it },
                        label = { Text("Code Snippet (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = optionA,
                    onValueChange = { optionA = it },
                    label = { Text("Option A") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = optionB,
                    onValueChange = { optionB = it },
                    label = { Text("Option B") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = optionC,
                    onValueChange = { optionC = it },
                    label = { Text("Option C") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = optionD,
                    onValueChange = { optionD = it },
                    label = { Text("Option D") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Correct Answer:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("A", "B", "C", "D").forEach { opt ->
                        FilterChip(
                            selected = correctAnswer == opt,
                            onClick = { correctAnswer = opt },
                            label = { Text(opt, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Detailed Explanation") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (questionText.isNotBlank() && optionA.isNotBlank() && optionB.isNotBlank()) {
                        onAdd(
                            category, difficulty, questionText,
                            codeSnippet.ifBlank { null },
                            optionA, optionB,
                            optionC.ifBlank { "None of the above" },
                            optionD.ifBlank { "All of the above" },
                            correctAnswer,
                            explanation.ifBlank { "Solution based on core $category principles." }
                        )
                    }
                }
            ) {
                Text("Add to Bank")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
