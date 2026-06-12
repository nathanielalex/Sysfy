package com.example.sysfy

import android.app.Application
import com.example.sysfy.data.database.AppDatabase
import com.example.sysfy.data.repository.QuizRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SysfyApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { QuizRepository(database.quizDao()) }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        // Pre-populate the database with mock quizzes asynchronously on IO thread
        applicationScope.launch(Dispatchers.IO) {
            repository.prePopulateDatabase()
        }
    }
}
