@file:Suppress("SpellCheckingInspection")

package com.example.quizapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizapp.R
import com.example.quizapp.data.model.AnswerScale
import com.example.quizapp.data.model.Question

@Composable
fun QuizScreen(
    questions: List<Question>,
    onBackToForm: () -> Unit,
    onQuizCompleted: (Map<Question, AnswerScale>) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Question, AnswerScale>() }

    if (questions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Impossible de charger les questions.\nVérifiez le fichier res/raw/profils.json.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val progress = (currentIndex + 1).toFloat() / questions.size

    // Animation de balayage brillant (sans effet de flottement)
    val infiniteTransition = rememberInfiniteTransition(label = "ShineAnimation")
    val shineOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShineSweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
    ) {
        // -----------------------------------------------------------
        // Vagues 3D monochrome en arrière-plan
        // -----------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE5E5EA), Color(0xFFF5F5F7))
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val backPath = Path().apply {
                    moveTo(0f, h * 0.2f)
                    cubicTo(w * 0.35f, h * 0.8f, w * 0.65f, 0f, w, h * 0.5f)
                    lineTo(w, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(
                    path = backPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1C1C1E), Color(0xFF48484A)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )

                val midPath = Path().apply {
                    moveTo(0f, h * 0.65f)
                    cubicTo(w * 0.30f, h * 0.20f, w * 0.70f, h * 1.05f, w, h * 0.40f)
                    lineTo(w, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(
                    path = midPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF2C2C2E), Color(0xFF636366)),
                        start = Offset(0f, h * 0.5f),
                        end = Offset(w, 0f)
                    )
                )

                val frontPath = Path().apply {
                    moveTo(0f, h * 0.85f)
                    cubicTo(w * 0.40f, h * 0.45f, w * 0.60f, h * 0.95f, w, h * 0.70f)
                    lineTo(w, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(
                    path = frontPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color(0xFFD1D1D6).copy(alpha = 0.40f)
                        )
                    )
                )
            }
        }

        // -----------------------------------------------------------
        // Contenu du Quiz
        // -----------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // En-tête : Bouton Retour + Progression
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (currentIndex > 0) {
                            currentIndex--
                            answers.remove(questions[currentIndex])
                        } else {
                            onBackToForm()
                        }
                    }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.en_arriere),
                        contentDescription = "Retour",
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "Question ${currentIndex + 1}/${questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1C1C1E)
                )

                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1C1C1E)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Barre de progression élégante
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF1C1C1E),
                trackColor = Color.White.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // -----------------------------------------------------------
            // Carte Question (Style Glossy)
            // -----------------------------------------------------------
            AnimatedContent(
                targetState = currentQuestion,
                label = "QuestionAnimation"
            ) { targetQuestion ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0.20f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .background(Color(0xFF1C1C1E).copy(alpha = 0.85f))
                ) {
                    // Reflet brillant animé
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.22f),
                                        Color.White.copy(alpha = 0.04f),
                                        Color.Transparent
                                    ),
                                    start = Offset(shineOffset, 0f),
                                    end = Offset(shineOffset + 220f, 220f)
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = targetQuestion.text,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                lineHeight = 28.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // -----------------------------------------------------------
            // Options de Réponses (Couleur uniforme sans bordure interne)
            // -----------------------------------------------------------
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnswerScale.entries.forEach { scale ->
                    val isSelected = answers[currentQuestion] == scale

                    val cardBackground = if (isSelected) {
                        Color(0xFF1C1C1E)
                    } else {
                        Color.White
                    }

                    val textColor = if (isSelected) Color.White else Color(0xFF1C1C1E)

                    val borderColor = if (isSelected) {
                        Color.Black
                    } else {
                        Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isSelected) 8.dp else 2.dp,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .background(cardBackground)
                            .clickable {
                                answers[currentQuestion] = scale
                                if (currentIndex < questions.size - 1) {
                                    currentIndex++
                                } else {
                                    onQuizCompleted(answers)
                                }
                            }
                            .padding(vertical = 16.dp, horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = scale.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )

                            // Voyant de sélection
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isSelected) Color.White else Color(0xFFD1D1D6)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}