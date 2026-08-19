package com.example.quizapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizapp.R
import com.example.quizapp.data.local.StorageUtils
import com.example.quizapp.data.model.AnswerScale
import com.example.quizapp.data.model.Question
import com.example.quizapp.data.model.SavedResult
import com.example.quizapp.data.model.UserInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultScreen(
    userInfo: UserInfo,
    answers: Map<Question, AnswerScale>,
    onRestart: () -> Unit,
    onViewHistory: () -> Unit
) {
    val context = LocalContext.current

    val profileScores: List<Map.Entry<String, Int>> = remember(answers) {
        val scores = mutableMapOf<String, Int>()
        answers.forEach { (question, answer) ->
            val currentScore = scores.getOrDefault(question.profileCategory, 0)
            scores[question.profileCategory] = currentScore + answer.points
        }
        scores.entries.sortedByDescending { it.value }
    }

    val top3 = profileScores.take(3)
    val lastProfile = profileScores.lastOrNull()

    LaunchedEffect(answers) {
        if (top3.size >= 3 && lastProfile != null) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            StorageUtils.saveResult(
                context = context,
                result = SavedResult(
                    userName = userInfo.name,
                    topProfile1 = top3[0].key,
                    topScore1 = top3[0].value,
                    topProfile2 = top3[1].key,
                    topScore2 = top3[1].value,
                    topProfile3 = top3[2].key,
                    topScore3 = top3[2].value,
                    lastProfile = lastProfile.key,
                    lastScore = lastProfile.value,
                    date = dateStr
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Icône du résultat de fin
        Image(
            painter = painterResource(id = R.drawable.main),
            contentDescription = "Résultat",
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Résultats du Quiz",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Merci ${userInfo.name} !",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Vos 3 principaux profils :",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        top3.forEachIndexed { index, entry ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. ${entry.key}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${entry.value} pts",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (lastProfile != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Votre dernier profil est le ${lastProfile.key} avec ${lastProfile.value} points.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Recommencer le Quiz")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Voir l'historique des résultats")
        }
    }
}