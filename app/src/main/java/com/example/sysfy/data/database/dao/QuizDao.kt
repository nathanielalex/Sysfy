package com.example.sysfy.data.database.dao

import androidx.room.*
import com.example.sysfy.data.database.entities.QuizEntity
import com.example.sysfy.data.database.entities.QuizQuestionEntity
import com.example.sysfy.data.database.entities.QuizWithQuestions
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Query("""
        SELECT * FROM quizzes 
        WHERE (title LIKE '%' || :query || '%') 
          AND (:onlyShowUnattempted = 0 OR latestScore IS NULL) 
        ORDER BY id ASC 
        LIMIT :limit
    """)
    fun getQuizzesPage(query: String, onlyShowUnattempted: Boolean, limit: Int): Flow<List<QuizEntity>>

    @Transaction
    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    fun getQuizWithQuestions(quizId: Long): Flow<QuizWithQuestions?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(quizzes: List<QuizEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestionEntity>)

    @Query("UPDATE quizzes SET latestScore = :latestScore, latestTotalQuestions = :latestTotalQuestions WHERE id = :quizId")
    suspend fun updateQuizScore(quizId: Long, latestScore: Int?, latestTotalQuestions: Int?)

    @Query("SELECT COUNT(*) FROM quizzes")
    suspend fun getQuizzesCount(): Int

    @Query("DELETE FROM quizzes WHERE id = :quizId")
    suspend fun deleteQuizById(quizId: Long)

    @Transaction
    suspend fun insertQuizWithQuestions(quiz: QuizEntity, questions: List<QuizQuestionEntity>) {
        val quizId = insertQuiz(quiz)
        val questionsWithQuizId = questions.map { it.copy(quizId = quizId) }
        insertQuestions(questionsWithQuizId)
    }
}
