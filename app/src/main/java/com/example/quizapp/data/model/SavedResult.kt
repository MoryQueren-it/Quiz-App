package com.example.quizapp.data.model

data class SavedResult(
    val userName: String,
    val topProfile1: String,
    val topScore1: Int,
    val topProfile2: String,
    val topScore2: Int,
    val topProfile3: String,
    val topScore3: Int,
    val lastProfile: String,
    val lastScore: Int,
    val date: String
)