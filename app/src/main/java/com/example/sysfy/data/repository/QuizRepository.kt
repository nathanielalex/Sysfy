package com.example.sysfy.data.repository

import com.example.sysfy.data.database.dao.QuizDao
import com.example.sysfy.data.database.entities.QuizEntity
import com.example.sysfy.data.database.entities.QuizQuestionEntity
import com.example.sysfy.data.model.Quiz
import com.example.sysfy.data.model.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(private val quizDao: QuizDao) {

    private val topics = listOf(
        "Kotlin Coroutines" to "Asynchronous programming",
        "Jetpack Compose" to "Modern declarative UI toolkit",
    )

    private val dummyQuestions = listOf(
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
            question = "When designing a modern Android application using Clean Architecture principles, what is the primary role of the Domain Layer?",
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

    /**
     * Mappings between Database Entities and Domain Models.
     */
    private fun QuizEntity.toDomain(): Quiz = Quiz(
        id = id,
        title = title,
        description = description,
        questionsCount = questionsCount,
        latestScore = latestScore,
        latestTotalQuestions = latestTotalQuestions
    )

    private fun QuizQuestionEntity.toDomain(): QuizQuestion = QuizQuestion(
        question = question,
        options = options,
        correctAnswerIndex = correctAnswerIndex,
        explanation = explanation
    )

    /**
     * Fetches a paginated list of quizzes from SQLite local database,
     * filtering by search query on the title and optionally showing only unattempted quizzes.
     */
    fun getQuizzesPage(query: String, onlyShowUnattempted: Boolean, limit: Int): Flow<List<Quiz>> {
        return quizDao.getQuizzesPage(query, onlyShowUnattempted, limit).map { list ->
            list.map { it.toDomain() }
        }
    }

    /**
     * Fetches a single quiz and all its associated questions by its ID.
     */
    fun getQuizWithQuestions(quizId: Long): Flow<Pair<Quiz, List<QuizQuestion>>?> {
        return quizDao.getQuizWithQuestions(quizId).map { relation ->
            relation?.let {
                val domainQuiz = it.quiz.toDomain()
                val domainQuestions = it.questions.map { questionEntity -> questionEntity.toDomain() }
                Pair(domainQuiz, domainQuestions)
            }
        }
    }

    /**
     * Updates the user's score for a completed quiz.
     */
    suspend fun updateQuizScore(quizId: Long, latestScore: Int, latestTotalQuestions: Int) {
        quizDao.updateQuizScore(quizId, latestScore, latestTotalQuestions)
    }

    /**
     * Pre-populates the SQLite database with 50 mock quizzes and questions if empty.
     */
    suspend fun prePopulateDatabase() {
        if (quizDao.getQuizzesCount() == 0) {
            val questionsToInsert = mutableListOf<QuizQuestionEntity>()

            topics.forEachIndexed { index, topicPair ->
                val quizIndex = index + 1

                val questionsCount = 5 + (quizIndex * 3) % 11 // Questions range from 5 to 15
                val hasAttempt = quizIndex % 3 != 0
                val scoreOffset = (quizIndex * 7) % (questionsCount + 1)
                val latestScore = if (hasAttempt) scoreOffset else null

                val quizEntity = QuizEntity(
                    title = topicPair.first,
                    description = "Test your knowledge on ${topicPair.second.lowercase()} with this quick quiz.",
                    questionsCount = questionsCount,
                    latestScore = latestScore,
                    latestTotalQuestions = if (hasAttempt) questionsCount else null
                )

                val quizId = quizDao.insertQuiz(quizEntity)

                repeat(questionsCount) { qIndex ->
                    val dummyQ = dummyQuestions[qIndex % dummyQuestions.size]
                    questionsToInsert.add(
                        QuizQuestionEntity(
                            quizId = quizId,
                            question = dummyQ.question,
                            options = dummyQ.options,
                            correctAnswerIndex = dummyQ.correctAnswerIndex,
                            explanation = dummyQ.explanation
                        )
                    )
                }
            }

            quizDao.insertQuestions(questionsToInsert)
        }
    }

    /**
     * Creates a new quiz with its associated questions inside SQLite.
     */
    suspend fun createQuizWithQuestions(title: String, description: String, questions: List<QuizQuestionEntity>) {
        val quizEntity = QuizEntity(
            title = title,
            description = description,
            questionsCount = questions.size,
            latestScore = null,
            latestTotalQuestions = null
        )
        quizDao.insertQuizWithQuestions(quizEntity, questions)
    }

    /**
     * Deletes a quiz and all its associated questions (via foreign key cascade) by its ID.
     */
    suspend fun deleteQuiz(quizId: Long) {
        quizDao.deleteQuizById(quizId)
    }
}
