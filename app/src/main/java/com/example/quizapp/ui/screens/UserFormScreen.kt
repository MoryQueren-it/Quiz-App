@file:Suppress("SpellCheckingInspection")

package com.example.quizapp.ui.screens

import android.util.Patterns
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizapp.R
import com.example.quizapp.data.model.UserInfo

@Composable
fun UserFormScreen(
    onStartQuiz: (UserInfo) -> Unit,
    onViewHistory: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        nameError = name.trim().isEmpty()
        emailError = !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
        phoneError = phone.trim().length < 8

        return !nameError && !emailError && !phoneError
    }

    // -----------------------------------------------------------
    // Animations de flottement et d'éclat lumineux
    // -----------------------------------------------------------
    val infiniteTransition = rememberInfiniteTransition(label = "FloatingAndShineAnimation")

    val cardOffsetY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CardFloating"
    )

    val shineOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShineSweep"
    )

    val bubble1OffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Bubble1"
    )

    val bubble2OffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Bubble2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
    ) {
        // -----------------------------------------------------------
        // Vagues 3D & Bulles flottantes monochrome
        // -----------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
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

            Box(
                modifier = Modifier
                    .offset(x = 30.dp, y = (40 + bubble1OffsetY).dp)
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-40).dp, y = (90 + bubble2OffsetY).dp)
                    .size(75.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.30f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // -----------------------------------------------------------
        // Contenu défilable
        // -----------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(45.dp))

            // Carte Bienvenue
            Box(
                modifier = Modifier
                    .offset(y = cardOffsetY.dp)
                    .fillMaxWidth(0.88f)
                    .shadow(18.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .border(
                        width = 1.4.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.20f)
                            )
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .background(Color(0xFF1C1C1E).copy(alpha = 0.80f))
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.25f),
                                    Color.White.copy(alpha = 0.05f),
                                    Color.Transparent
                                ),
                                start = Offset(shineOffset, 0f),
                                end = Offset(shineOffset + 220f, 220f)
                            )
                        )
                )

                Column(
                    modifier = Modifier.padding(vertical = 20.dp, horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Bienvenue !",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Image(
                            painter = painterResource(id = R.drawable.agitant_la_main),
                            contentDescription = "Salut",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "Remplissez vos informations pour commencer le test de profil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // -----------------------------------------------------------
            // Formulaire (Champs d'origine restaurés)
            // -----------------------------------------------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(24.dp))
                        .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Champ Nom
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; nameError = false },
                            label = { Text("Nom complet") },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.la_personne),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            isError = nameError,
                            supportingText = { if (nameError) Text("Veuillez saisir votre nom.") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1C1C1E),
                                unfocusedBorderColor = Color(0xFFD1D1D6)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Champ Email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; emailError = false },
                            label = { Text("Adresse email") },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.email),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = emailError,
                            supportingText = { if (emailError) Text("Format d'adresse email invalide.") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1C1C1E),
                                unfocusedBorderColor = Color(0xFFD1D1D6)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Champ Téléphone
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; phoneError = false },
                            label = { Text("Numéro de téléphone") },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.appel),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = phoneError,
                            supportingText = { if (phoneError) Text("Numéro invalide (8 chiffres min.).") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1C1C1E),
                                unfocusedBorderColor = Color(0xFFD1D1D6)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Bouton Valider
                        Button(
                            onClick = {
                                if (validate()) {
                                    onStartQuiz(UserInfo(name.trim(), email.trim(), phone.trim()))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1C1C1E),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "Commencer le Quiz",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bouton Historique
                OutlinedButton(
                    onClick = onViewHistory,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF1C1C1E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(Color.White, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.historique_des_commandes),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Consulter l'historique",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}