package com.example.sysfy.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysfy.data.model.QuizQuestion
import com.example.sysfy.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val hasSubmitted: Boolean = false,
    val score: Int = 0,
    val isQuizFinished: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentQuestionIndex)
}

class QuizViewModel(
    private val quizId: Long,
    private val repository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadQuizQuestions()
    }

    private fun loadQuizQuestions() {
        viewModelScope.launch {
            repository.getQuizWithQuestions(quizId).collect { quizWithQuestions ->
                quizWithQuestions?.let { (_, questions) ->
                    _uiState.update { it.copy(questions = questions) }
                }
            }
        }
    }

    fun selectOption(index: Int) {
        if (_uiState.value.hasSubmitted) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitAnswer() {
        val currentState = _uiState.value
        if (currentState.hasSubmitted || currentState.selectedOptionIndex == null) return

        val currentQuestion = currentState.currentQuestion ?: return
        val isCorrect = currentState.selectedOptionIndex == currentQuestion.correctAnswerIndex
        val newScore = if (isCorrect) currentState.score + 1 else currentState.score

        _uiState.update {
            it.copy(
                hasSubmitted = true,
                score = newScore
            )
        }
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        if (!currentState.hasSubmitted) return

        val nextIndex = currentState.currentQuestionIndex + 1
        if (nextIndex < currentState.questions.size) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    selectedOptionIndex = null,
                    hasSubmitted = false
                )
            }
        } else {
            saveScore(currentState.score, currentState.questions.size)
            _uiState.update {
                it.copy(isQuizFinished = true)
            }
        }
    }

    private fun saveScore(score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            repository.updateQuizScore(quizId, score, totalQuestions)
        }
    }

    fun retakeQuiz() {
        _uiState.update {
            it.copy(
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                hasSubmitted = false,
                score = 0,
                isQuizFinished = false
            )
        }
    }
}
