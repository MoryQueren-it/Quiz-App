// Gestion de la sauvegarde, la lecture et la suppression de l'historique dans SharedPreferences.
package com.example.quizapp.data.local

import android.content.Context
import com.example.quizapp.data.model.SavedResult
import org.json.JSONArray
import org.json.JSONObject

object StorageUtils {
    private const val PREF_NAME = "quiz_prefs"
    private const val KEY_HISTORY = "quiz_history"

    // Enregistrement d'un nouveau résultat
    fun saveResult(context: Context, result: SavedResult) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val historyJson = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
        val jsonArray = JSONArray(historyJson)

        val newObj = JSONObject().apply {
            put("userName", result.userName)
            put("topProfile1", result.topProfile1)
            put("topScore1", result.topScore1)
            put("topProfile2", result.topProfile2)
            put("topScore2", result.topScore2)
            put("topProfile3", result.topProfile3)
            put("topScore3", result.topScore3)
            put("lastProfile", result.lastProfile)
            put("lastScore", result.lastScore)
            put("date", result.date)
        }

        jsonArray.put(newObj)
        prefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply()
    }

    // Récupération de la liste complète des résultats
    fun getHistory(context: Context): List<SavedResult> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val historyJson = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
        val jsonArray = JSONArray(historyJson)
        val list = mutableListOf<SavedResult>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                SavedResult(
                    userName = obj.optString("userName", ""),
                    topProfile1 = obj.optString("topProfile1", ""),
                    topScore1 = obj.optInt("topScore1", 0),
                    topProfile2 = obj.optString("topProfile2", ""),
                    topScore2 = obj.optInt("topScore2", 0),
                    topProfile3 = obj.optString("topProfile3", ""),
                    topScore3 = obj.optInt("topScore3", 0),
                    lastProfile = obj.optString("lastProfile", ""),
                    lastScore = obj.optInt("lastScore", 0),
                    date = obj.optString("date", "")
                )
            )
        }
        return list.reversed()
    }

    // Suppression d'une entrée spécifique
    fun deleteResult(context: Context, result: SavedResult) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val historyJson = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
        val jsonArray = JSONArray(historyJson)
        val updatedArray = JSONArray()

        var deleted = false
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)

            // Verification de la correspondance pour cibler l'élément
            val isMatch = !deleted &&
                    obj.optString("userName") == result.userName &&
                    obj.optString("date") == result.date &&
                    obj.optString("topProfile1") == result.topProfile1 &&
                    obj.optInt("topScore1") == result.topScore1

            if (isMatch) {
                deleted = true
            } else {
                updatedArray.put(obj)
            }
        }

        prefs.edit().putString(KEY_HISTORY, updatedArray.toString()).apply()
    }
}