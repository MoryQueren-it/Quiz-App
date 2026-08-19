package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.quizapp.data.local.JsonUtils
import com.example.quizapp.data.model.AnswerScale
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.UserInfo
import com.example.quizapp.ui.screens.HistoryScreen
import com.example.quizapp.ui.screens.QuizScreen
import com.example.quizapp.ui.screens.ResultScreen
import com.example.quizapp.ui.screens.UserFormScreen

sealed interface QuizState {
    object Form : QuizState
    data class Quiz(val userInfo: UserInfo) : QuizState
    data class Result(val userInfo: UserInfo, val answers: Map<Question, AnswerScale>) : QuizState
    object History : QuizState
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val questions = JsonUtils.loadQuestions(this)

        setContent {
            // Design Épuré 80% Blanc / Noir Moderne
            val modernColorScheme = lightColorScheme(
                primary = Color(0xFF121212),
                onPrimary = Color.White,
                secondary = Color(0xFF2D3748),
                onSecondary = Color.White,
                background = Color(0xFFF8F9FA),
                surface = Color.White,
                onSurface = Color(0xFF1A202C),
                surfaceVariant = Color(0xFFF1F5F9),
                errorContainer = Color(0xFFFFF5F5),
                onErrorContainer = Color(0xFFE53E3E)
            )

            MaterialTheme(colorScheme = modernColorScheme) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFFFFFF),
                                    Color(0xFFF1F5F9)
                                )
                            )
                        ),
                    color = Color.Transparent
                ) {
                    var currentState by remember { mutableStateOf<QuizState>(QuizState.Form) }

                    when (val state = currentState) {
                        is QuizState.Form -> {
                            UserFormScreen(
                                onStartQuiz = { info: UserInfo ->
                                    currentState = QuizState.Quiz(info)
                                },
                                onViewHistory = {
                                    currentState = QuizState.History
                                }
                            )
                        }

                        is QuizState.Quiz -> {
                            QuizScreen(
                                questions = questions,
                                onBackToForm = {
                                    currentState = QuizState.Form
                                },
                                onQuizCompleted = { answersMap: Map<Question, AnswerScale> ->
                                    currentState = QuizState.Result(state.userInfo, answersMap)
                                }
                            )
                        }

                        is QuizState.Result -> {
                            ResultScreen(
                                userInfo = state.userInfo,
                                answers = state.answers,
                                onRestart = {
                                    // Relance le quiz directement avec le même utilisateur
                                    currentState = QuizState.Quiz(state.userInfo)
                                },
                                onViewHistory = {
                                    currentState = QuizState.History
                                }
                            )
                        }

                        is QuizState.History -> {
                            HistoryScreen(
                                onBack = {
                                    currentState = QuizState.Form
                                },
                                onRestartWithUser = { userInfo ->
                                    // Relance le quiz avec le profil sélectionné
                                    currentState = QuizState.Quiz(userInfo)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}