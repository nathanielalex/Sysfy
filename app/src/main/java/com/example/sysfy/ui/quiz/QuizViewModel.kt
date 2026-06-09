package com.example.sysfy.ui.quiz

import androidx.lifecycle.ViewModel
import com.example.sysfy.data.model.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

class QuizViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadDummyQuestions()
    }

    private fun loadDummyQuestions() {
        val dummyData = listOf(
            QuizQuestion(
                question = "What is the primary language used for Android development currently recommended by Google?",
                options = listOf("Java", "Kotlin", "C++", "Dart"),
                correctAnswerIndex = 1,
                explanation = "Kotlin was announced as the preferred language for Android app developers by Google in 2019."
            ),
            QuizQuestion(
                question = "Which Jetpack component is used to manage UI-related data in a lifecycle-conscious way?",
                options = listOf("Room", "Navigation", "ViewModel", "WorkManager"),
                correctAnswerIndex = 2,
                explanation = "ViewModel is designed to store and manage UI-related data, allowing data to survive configuration changes such as screen rotations."
            ),
            QuizQuestion(
                question = "This is a very long question designed to test the layout capabilities of the UI. When designing a modern Android application using Clean Architecture principles, what is the primary role of the Domain Layer?",
                options = listOf(
                    "To handle all network requests and local database transactions.",
                    "To encapsulate the core business logic of the application, completely independent of the UI and data frameworks.",
                    "To define the Jetpack Compose UI screens and animations.",
                    "To act as a dependency injection container for the entire application."
                ),
                correctAnswerIndex = 1,
                explanation = "The Domain Layer is the most central layer and contains entities and use cases. It should have no dependencies on Android frameworks or other outer layers."
            ),
            QuizQuestion(
                question = "What is the purpose of Jetpack Compose?",
                options = listOf(
                    "A tool for managing background tasks.",
                    "A modern toolkit for building native Android UI.",
                    "A library for dependency injection.",
                    "An ORM for SQLite database."
                ),
                correctAnswerIndex = 1,
                explanation = "Jetpack Compose is Android's modern toolkit for building native UI, simplifying and accelerating UI development."
            ),
            QuizQuestion(
                question = "Which of the following is NOT a fundamental component of Android?",
                options = listOf("Activity", "Service", "Broadcast Receiver", "Network Manager"),
                correctAnswerIndex = 3,
                explanation = "The four fundamental components are Activity, Service, Broadcast Receiver, and Content Provider."
            ),
            QuizQuestion(
                question = "What does ADB stand for?",
                options = listOf("Android Debug Bridge", "Application Data Base", "Android Device Builder", "Automated Debugging Bot"),
                correctAnswerIndex = 0,
                explanation = "ADB stands for Android Debug Bridge, a versatile command-line tool that lets you communicate with a device."
            ),
            QuizQuestion(
                question = "In Jetpack Compose, how do you manage state that should survive recompositions?",
                options = listOf("Using static variables", "Using remember and mutableStateOf", "Using SharedPreferences", "By storing it in the Activity instance"),
                correctAnswerIndex = 1,
                explanation = "You use 'remember' to keep the state across recompositions and 'mutableStateOf' to trigger a recomposition when the state changes."
            ),
            QuizQuestion(
                question = "What is a Coroutine in Kotlin?",
                options = listOf("A lightweight thread", "A new type of variable", "A UI component", "A database engine"),
                correctAnswerIndex = 0,
                explanation = "Coroutines are light-weight threads, used for managing background tasks and asynchronous code in Kotlin."
            ),
            QuizQuestion(
                question = "Which annotation is used in Room to define a database entity?",
                options = listOf("@Table", "@Database", "@Entity", "@Model"),
                correctAnswerIndex = 2,
                explanation = "@Entity is used to mark a class as a database table in Room."
            ),
            QuizQuestion(
                question = "What is the role of a Repository in the recommended Android Architecture?",
                options = listOf("To render UI elements on the screen", "To manage the application lifecycle", "To act as a single source of truth and mediate between different data sources", "To handle intent resolutions"),
                correctAnswerIndex = 2,
                explanation = "A Repository abstracts access to multiple data sources (like network and local database) and provides a clean API for the rest of the app."
            ),
            QuizQuestion(
                question = "Which intent is used to start a new Activity and expect a result back?",
                options = listOf("startActivity", "startActivityForResult (or registerForActivityResult)", "launchActivity", "sendBroadcast"),
                correctAnswerIndex = 1,
                explanation = "While startActivityForResult was traditionally used, the modern approach is using the Activity Result API (registerForActivityResult)."
            ),
            QuizQuestion(
                question = "What layout manager is best for arranging items in a flexible grid or list with recycler view?",
                options = listOf("LinearLayoutManager", "GridLayoutManager", "ConstraintLayout", "Both A and B"),
                correctAnswerIndex = 3,
                explanation = "For a RecyclerView, you typically use LinearLayoutManager for lists and GridLayoutManager for grids."
            ),
            QuizQuestion(
                question = "What file is considered the manifest of an Android app?",
                options = listOf("build.gradle", "AndroidManifest.xml", "strings.xml", "main.xml"),
                correctAnswerIndex = 1,
                explanation = "AndroidManifest.xml describes essential information about the app to the Android build tools, the Android operating system, and Google Play."
            ),
            QuizQuestion(
                question = "How do you request a permission at runtime in Android 6.0 and above?",
                options = listOf("Just declare it in Manifest", "Use ActivityCompat.requestPermissions", "Change settings programmatically", "Root the device"),
                correctAnswerIndex = 1,
                explanation = "Dangerous permissions must be requested at runtime using the requestPermissions API."
            ),
            QuizQuestion(
                question = "What is the primary use of Context in Android?",
                options = listOf("To provide a link to the application's environment and resources", "To manage multiple threads", "To define the UI layout", "To compile the application"),
                correctAnswerIndex = 0,
                explanation = "Context is an interface to global information about an application environment, allowing access to resources, databases, preferences, etc."
            )
        )
        _uiState.update { it.copy(questions = dummyData) }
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
            _uiState.update {
                it.copy(isQuizFinished = true)
            }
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
