// Utilitaire pour le chargement et le parsing du fichier JSON des questions.
package com.example.quizapp.data.local

import android.content.Context
import android.util.Log
import com.example.quizapp.R
import com.example.quizapp.data.model.Question
import org.json.JSONObject

object JsonUtils {
    fun loadQuestions(context: Context): List<Question> {
        val questions = mutableListOf<Question>()
        try {
            // Lecture du fichier JSON dans raw
            val inputStream = context.resources.openRawResource(R.raw.profils)
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            var questionIdCounter = 1

            // Parsing des catégories et des questions
            val categories = jsonObject.keys()
            while (categories.hasNext()) {
                val categoryKey = categories.next()
                val questionsArray = jsonObject.getJSONArray(categoryKey)
                val formattedCategory = categoryKey.replaceFirstChar { it.uppercase() }

                for (i in 0 until questionsArray.length()) {
                    val rawQuestionText = questionsArray.getString(i)

                    // Nettoyage du texte de la question
                    val cleanedText = rawQuestionText
                        .replace(Regex("^Q\\d+\\s*"), "")
                        .replace("*", "")
                        .trim()

                    questions.add(
                        Question(
                            id = questionIdCounter++,
                            text = cleanedText,
                            profileCategory = formattedCategory
                        )
                    )
                }
            }

            // Tri par ID
            questions.sortBy { it.id }
        } catch (e: Exception) {
            Log.e("JsonUtils", "Erreur lors du chargement de profils.json", e)
        }
        return questions
    }
}