package com.example.sysfy.data.repository

import com.example.sysfy.data.database.dao.QuizDao
import com.example.sysfy.data.database.entities.QuizEntity
import com.example.sysfy.data.database.entities.QuizQuestionEntity
import com.example.sysfy.data.model.Quiz
import com.example.sysfy.data.model.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(private val quizDao: QuizDao) {

    private data class PrepopulatedQuiz(
        val title: String,
        val description: String,
        val questions: List<QuizQuestion>
    )

    private val prepopulatedQuizzes = listOf(
        PrepopulatedQuiz(
            title = "Kotlin Coroutines",
            description = "Test your knowledge on asynchronous programming with this quick quiz.",
            questions = listOf(
                QuizQuestion(
                    question = "What is a Coroutine in Kotlin?",
                    options = listOf("A lightweight thread", "A new type of variable", "A UI component", "A database engine"),
                    correctAnswerIndex = 0,
                    explanation = "Coroutines are light-weight threads, meaning they are launched in the context of a thread but are not bound to any particular thread."
                ),
                QuizQuestion(
                    question = "Which coroutine builder is used to start a new coroutine without blocking the current thread and returns a Job?",
                    options = listOf("runBlocking", "launch", "async", "withContext"),
                    correctAnswerIndex = 1,
                    explanation = "The 'launch' builder starts a new coroutine in the background and returns a Job object, which can be used to manage its lifecycle."
                ),
                QuizQuestion(
                    question = "Which coroutine builder returns a Deferred that can be awaited for a result?",
                    options = listOf("launch", "runBlocking", "async", "withContext"),
                    correctAnswerIndex = 2,
                    explanation = "The 'async' builder returns a Deferred<T>, which represents a future light-weight value that you can retrieve using await()."
                ),
                QuizQuestion(
                    question = "Which dispatcher should be used for running CPU-intensive operations in Coroutines?",
                    options = listOf("Dispatchers.Main", "Dispatchers.IO", "Dispatchers.Default", "Dispatchers.Unconfined"),
                    correctAnswerIndex = 2,
                    explanation = "Dispatchers.Default is optimized for CPU-intensive tasks, such as sorting lists, parsing JSON, or performing complex calculations."
                ),
                QuizQuestion(
                    question = "Which dispatcher is designed for offloading blocking I/O tasks like network or disk operations?",
                    options = listOf("Dispatchers.Main", "Dispatchers.IO", "Dispatchers.Default", "Dispatchers.Unconfined"),
                    correctAnswerIndex = 1,
                    explanation = "Dispatchers.IO is backed by a shared pool of on-demand threads and is designed for blocking I/O operations."
                ),
                QuizQuestion(
                    question = "How do you switch the execution context of a coroutine block safely inside a suspending function?",
                    options = listOf("Using Thread.sleep()", "Using switchContext()", "Using withContext()", "Using runBlocking"),
                    correctAnswerIndex = 2,
                    explanation = "The 'withContext' function allows you to switch the dispatcher context of a coroutine block while keeping it suspendable."
                ),
                QuizQuestion(
                    question = "What keyword is used to declare a function that can pause and resume execution without blocking?",
                    options = listOf("suspend", "defer", "async", "await"),
                    correctAnswerIndex = 0,
                    explanation = "The 'suspend' modifier marks a function as suspendable, allowing it to yield control and be resumed later."
                ),
                QuizQuestion(
                    question = "What scope is typically tied to the lifecycle of a ViewModel for launching coroutines?",
                    options = listOf("GlobalScope", "lifecycleScope", "viewModelScope", "CoroutineScope"),
                    correctAnswerIndex = 2,
                    explanation = "viewModelScope is a predefined CoroutineScope tied to each ViewModel's lifecycle, automatically cancelling active jobs when the ViewModel is cleared."
                )
            )
        ),
        PrepopulatedQuiz(
            title = "Jetpack Compose",
            description = "Test your knowledge on modern declarative UI toolkit with this quick quiz.",
            questions = listOf(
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
                    question = "In Jetpack Compose, how do you manage state that should survive recompositions?",
                    options = listOf("Using static variables", "Using remember and mutableStateOf", "Using SharedPreferences", "By storing it in the Activity instance"),
                    correctAnswerIndex = 1,
                    explanation = "You use 'remember' to keep the state across recompositions and 'mutableStateOf' to trigger a recomposition when the state changes."
                ),
                QuizQuestion(
                    question = "Which Composable function is used to create a scrollable vertical list of items efficiently, similar to RecyclerView?",
                    options = listOf("Column", "ScrollView", "LazyColumn", "ListView"),
                    correctAnswerIndex = 2,
                    explanation = "LazyColumn only composes and lays out items that are currently visible on the screen, making it highly efficient for long lists."
                ),
                QuizQuestion(
                    question = "What is the purpose of the Modifier in Jetpack Compose?",
                    options = listOf(
                        "To declare database schemas",
                        "To change the Kotlin compiler configuration",
                        "To decorate or extend a Composable (styling, layout, behavior)",
                        "To handle navigation events"
                    ),
                    correctAnswerIndex = 2,
                    explanation = "Modifiers allow you to decorate a composable, e.g., set background, size, padding, add click listeners, or clip shapes."
                ),
                QuizQuestion(
                    question = "Which Composable should be used to display an image asset in Jetpack Compose?",
                    options = listOf("ImageView", "Image", "Picture", "Canvas"),
                    correctAnswerIndex = 1,
                    explanation = "The standard 'Image' Composable is used to display pictures, vector graphics, or painter objects."
                ),
                QuizQuestion(
                    question = "How does recomposition work in Jetpack Compose?",
                    options = listOf(
                        "It re-executes the entire application UI from scratch",
                        "It calls only the affected Composable functions when their inputs change",
                        "It restarts the Android Activity",
                        "It clears the Room database cache"
                    ),
                    correctAnswerIndex = 1,
                    explanation = "Compose is smart: it detects state changes and only recomposes the specific Composable functions that read that state."
                ),
                QuizQuestion(
                    question = "Which helper is used to keep composable state across configuration changes like screen rotation?",
                    options = listOf("remember", "rememberSaveable", "viewModel", "mutableStateOf"),
                    correctAnswerIndex = 1,
                    explanation = "rememberSaveable behaves similarly to remember, but the retained value survives activity recreation or process recreation via Bundle."
                ),
                QuizQuestion(
                    question = "What Composable function represents a standard Material Design screen structure, offering slots for a TopBar, BottomBar, and FAB?",
                    options = listOf("ScreenLayout", "Scaffold", "CoordinatorLayout", "MaterialPage"),
                    correctAnswerIndex = 1,
                    explanation = "Scaffold provides standard layout slots for top/bottom bars, floating action buttons, and snackbars, ensuring correct layout offsets."
                )
            )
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
     * Pre-populates the SQLite database with mock quizzes and questions if empty.
     */
    suspend fun prePopulateDatabase() {
        if (quizDao.getQuizzesCount() == 0) {
            val questionsToInsert = mutableListOf<QuizQuestionEntity>()

            prepopulatedQuizzes.forEachIndexed { index, prepopulatedQuiz ->
                val quizIndex = index + 1
                val questionsCount = prepopulatedQuiz.questions.size

                val hasAttempt = quizIndex % 3 != 0
                val scoreOffset = (quizIndex * 7) % (questionsCount + 1)
                val latestScore = if (hasAttempt) scoreOffset else null

                val quizEntity = QuizEntity(
                    title = prepopulatedQuiz.title,
                    description = prepopulatedQuiz.description,
                    questionsCount = questionsCount,
                    latestScore = latestScore,
                    latestTotalQuestions = if (hasAttempt) questionsCount else null
                )

                val quizId = quizDao.insertQuiz(quizEntity)

                prepopulatedQuiz.questions.forEach { question ->
                    questionsToInsert.add(
                        QuizQuestionEntity(
                            quizId = quizId,
                            question = question.question,
                            options = question.options,
                            correctAnswerIndex = question.correctAnswerIndex,
                            explanation = question.explanation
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
