package com.example.sysfy.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysfy.data.database.entities.QuizQuestionEntity
import com.example.sysfy.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray

data class AddQuizUiState(
    val title: String = "",
    val description: String = "",
    val jsonContent: String = "",
    val validationResult: Boolean? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AddQuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AddQuizUiState())
    val uiState: StateFlow<AddQuizUiState> = _uiState.asStateFlow()

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title, errorMessage = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onJsonContentChanged(jsonContent: String) {
        _uiState.update { it.copy(jsonContent = jsonContent, validationResult = null, errorMessage = null) }
    }

    fun validateJson() {
        val json = _uiState.value.jsonContent
        val isValid = parseQuestions(json) != null
        _uiState.update { it.copy(validationResult = isValid) }
    }

    fun createQuiz() {
        val currentState = _uiState.value
        val title = currentState.title.trim()
        val description = currentState.description.trim()
        val json = currentState.jsonContent.trim()

        if (title.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Quiz title cannot be empty") }
            return
        }

        val questions = parseQuestions(json)
        if (questions == null) {
            _uiState.update { it.copy(errorMessage = "Invalid JSON structure or empty options") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                repository.createQuizWithQuestions(title, description, questions)
                _uiState.update { it.copy(isSuccess = true, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Failed to create quiz", isLoading = false) }
            }
        }
    }

    private fun parseQuestions(json: String): List<QuizQuestionEntity>? {
        if (json.isBlank()) return null
        return try {
            val trimmed = json.trim()
            val jsonArray = JSONArray(trimmed)
            if (jsonArray.length() == 0) return null

            val list = mutableListOf<QuizQuestionEntity>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val questionText = obj.getString("question")
                val optionsArray = obj.getJSONArray("options")
                val options = mutableListOf<String>()
                for (j in 0 until optionsArray.length()) {
                    options.add(optionsArray.getString(j))
                }
                val correctAnswerIndex = obj.getInt("correctAnswerIndex")
                val explanation = obj.optString("explanation", "")

                if (questionText.isBlank() || options.size < 2 || correctAnswerIndex !in options.indices) {
                    return null
                }
                list.add(
                    QuizQuestionEntity(
                        quizId = 0,
                        question = questionText,
                        options = options,
                        correctAnswerIndex = correctAnswerIndex,
                        explanation = explanation
                    )
                )
            }
            list
        } catch (e: Exception) {
            null
        }
    }
}
