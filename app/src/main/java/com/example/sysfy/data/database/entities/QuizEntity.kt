package com.example.sysfy.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val questionsCount: Int,
    val latestScore: Int?,
    val latestTotalQuestions: Int?
)
