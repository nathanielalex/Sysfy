package com.example.sysfy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sysfy.data.repository.QuizRepository
import com.example.sysfy.ui.home.HomeScreen
import com.example.sysfy.ui.home.HomeViewModel
import com.example.sysfy.ui.theme.SysfyTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as SysfyApplication).repository

        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return HomeViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        val viewModel = ViewModelProvider(this, viewModelFactory)[HomeViewModel::class.java]

        setContent {
            SysfyTheme {
                HomeScreen(
                    viewModel = viewModel,
                    onQuizClick = { quizId ->
                        val intent = Intent(this, QuizActivity::class.java).apply {
                            putExtra("QUIZ_ID", quizId)
                        }
                        startActivity(intent)
                    },
                    onAddQuizClick = {
                        val intent = Intent(this, AddQuizActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}