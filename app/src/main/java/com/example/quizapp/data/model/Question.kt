package com.example.quizapp.data.model

data class Question(
    val id: Int,
    val text: String,
    val profileCategory: String
)

enum class AnswerScale(val points: Int, val label: String) {
    TOTALEMENT_EN_DESACCORD(1, "Totalement en désaccord"),
    EN_DESACCORD(2, "En désaccord"),
    NEUTRE(3, "Neutre"),
    EN_ACCORD(4, "En accord"),
    TOTALEMENT_EN_ACCORD(5, "Totalement en accord")
}