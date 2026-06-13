package com.example.sysfy.ui.quiz

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun QuizScreen(
    viewModel: QuizViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isQuizFinished) {
        QuizResultsScreen(
            score = uiState.score,
            totalQuestions = uiState.questions.size,
            onRetake = { viewModel.retakeQuiz() },
            onBackHome = onNavigateBack
        )
    } else {
        ActiveQuizScreen(
            uiState = uiState,
            onOptionSelected = { viewModel.selectOption(it) },
            onSubmit = { viewModel.submitAnswer() },
            onNext = { viewModel.nextQuestion() },
            onNavigateBack = onNavigateBack
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveQuizScreen(
    uiState: QuizUiState,
    onOptionSelected: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        val currentQuestion = uiState.currentQuestion ?: return@Scaffold
        val totalQuestions = uiState.questions.size

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Progress Indicator
            Text(
                text = "Question ${uiState.currentQuestionIndex + 1} of $totalQuestions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            LinearProgressIndicator(
                progress = { (uiState.currentQuestionIndex + 1).toFloat() / totalQuestions.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )

            // Question Text
            Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Options
            currentQuestion.options.forEachIndexed { index, optionText ->
                val isSelected = uiState.selectedOptionIndex == index
                val isCorrectAnswer = index == currentQuestion.correctAnswerIndex

                val backgroundColor = when {
                    !uiState.hasSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                    !uiState.hasSubmitted -> MaterialTheme.colorScheme.surface
                    uiState.hasSubmitted && isCorrectAnswer -> MaterialTheme.colorScheme.tertiaryContainer
                    uiState.hasSubmitted && isSelected && !isCorrectAnswer -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }

                val borderColor = when {
                    !uiState.hasSubmitted && isSelected -> MaterialTheme.colorScheme.primary
                    uiState.hasSubmitted && isCorrectAnswer -> MaterialTheme.colorScheme.tertiary
                    uiState.hasSubmitted && isSelected && !isCorrectAnswer -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(backgroundColor)
                        .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                        .clickable(
                            enabled = !uiState.hasSubmitted,
                            onClick = { onOptionSelected(index) }
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // A, B, C, D indicator
                        val letter = (65 + index).toChar()
                        Text(
                            text = "$letter.",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        
                        Text(
                            text = optionText,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (uiState.hasSubmitted) {
                            if (isCorrectAnswer) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = MaterialTheme.colorScheme.tertiary)
                            } else if (isSelected) {
                                Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Feedback Section
            if (uiState.hasSubmitted) {
                val isCorrect = uiState.selectedOptionIndex == currentQuestion.correctAnswerIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isCorrect) "Correct!" else "Incorrect",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isCorrect) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentQuestion.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Button
            if (!uiState.hasSubmitted) {
                Button(
                    onClick = onSubmit,
                    enabled = uiState.selectedOptionIndex != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Submit Answer")
                }
            } else {
                val isLastQuestion = uiState.currentQuestionIndex == totalQuestions - 1
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(if (isLastQuestion) "Finish Quiz" else "Next Question")
                }
            }
            
            // Extra padding at bottom for easier scrolling
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultsScreen(
    score: Int,
    totalQuestions: Int,
    onRetake: () -> Unit,
    onBackHome: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Results") },
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val percentage = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
            
            Text(
                text = "Quiz Completed!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score / $totalQuestions",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            val message = when {
                percentage == 100 -> "Perfect score! Outstanding job!"
                percentage >= 80 -> "Great work! You know your stuff."
                percentage >= 50 -> "Good effort, but there's room for improvement."
                else -> "Keep studying! You'll get it next time."
            }
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onRetake,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retake Quiz")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Home")
            }
        }
    }
}
