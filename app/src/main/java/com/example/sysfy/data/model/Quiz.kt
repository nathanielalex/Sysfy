package com.example.sysfy.data.model

/**
 * Domain representation of a Quiz in the Sysfy application.
 */
data class Quiz(
    val id: Long,
    val title: String,
    val description: String,
    val questionsCount: Int,
    val latestScore: Int?,
    val latestTotalQuestions: Int?
)
