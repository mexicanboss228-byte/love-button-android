package com.lovebutton.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lovebutton.app.data.ComplimentRepository
import com.lovebutton.app.ui.theme.LoveButtonTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Rose = Color(0xFFD85C87)
private val DeepRose = Color(0xFF9F4265)
private val Ink = Color(0xFF66384A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoveButtonTheme {
                var showIntro by rememberSaveable { mutableStateOf(true) }

                Crossfade(
                    targetState = showIntro,
                    animationSpec = tween(durationMillis = 420),
                    label = "launch-screen-transition"
                ) { showIntroScreen ->
                    if (showIntroScreen) {
                        LaunchIntroScreen(onFinished = { showIntro = false })
                    } else {
                        LoveButtonScreen()
                    }
                }
            }
        }
    }
}


@Composable
private fun LaunchIntroScreen(onFinished: () -> Unit) {
    val heartScale = remember { Animatable(0.72f) }
    val messageAlpha = remember { Animatable(0f) }
    val loveAlpha = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    val pulse by rememberInfiniteTransition(label = "intro-heart-pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "intro-heart-scale"
    )

    LaunchedEffect(Unit) {
        heartScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.50f, stiffness = 320f)
        )
        delay(100)
        messageAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
        delay(100)
        loveAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
        )
        delay(1150)
        screenAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 380)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8F5),
                        Color(0xFFFFEEF1),
                        Color(0xFFFFE5ED)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        BackgroundSparkles(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(204.dp)
                    .graphicsLayer {
                        scaleX = heartScale.value * pulse
                        scaleY = heartScale.value * pulse
                    }
                    .background(Rose.copy(alpha = 0.09f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(154.dp)
                        .shadow(
                            elevation = 18.dp,
                            shape = CircleShape,
                            ambientColor = Rose.copy(alpha = 0.24f),
                            spotColor = Rose.copy(alpha = 0.30f)
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFF49FBA), Color(0xFFD85C87))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "♥",
                        color = Color.White,
                        fontSize = 82.sp,
                        lineHeight = 88.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "это приложение\\nсделано только для тебя!",
                modifier = Modifier.graphicsLayer {
                    alpha = messageAlpha.value
                    translationY = (1f - messageAlpha.value) * 16.dp.toPx()
                },
                color = Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 23.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "❤️С любовью!❤️",
                modifier = Modifier.graphicsLayer {
                    alpha = loveAlpha.value
                    translationY = (1f - loveAlpha.value) * 12.dp.toPx()
                },
                color = DeepRose,
                fontFamily = FontFamily.Serif,
                fontSize = 23.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LoveButtonScreen() {
    var compliment by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val buttonScale = remember { Animatable(1f) }
    val haptic = LocalHapticFeedback.current

    val pulse by rememberInfiniteTransition(label = "heart-pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart-pulse-scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8F5),
                        Color(0xFFFFEEF1),
                        Color(0xFFFFE5ED)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        BackgroundSparkles(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "для тебя",
                color = DeepRose,
                fontFamily = FontFamily.Serif,
                fontSize = 38.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "маленькое напоминание о большой любви",
                color = Ink.copy(alpha = 0.72f),
                fontSize = 12.sp,
                letterSpacing = 0.35.sp,
                textAlign = TextAlign.Center
            )
        }

        HeartButton(
            pulse = pulse,
            scale = buttonScale.value,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                compliment = ComplimentRepository.next(compliment)
                scope.launch {
                    buttonScale.animateTo(0.93f, animationSpec = tween(90))
                    buttonScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f))
                }
            },
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-34).dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 24.dp, end = 24.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ComplimentCard(compliment = compliment)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "с любовью, просто так ♡",
                color = DeepRose.copy(alpha = 0.72f),
                fontFamily = FontFamily.Serif,
                fontSize = 14.sp,
                letterSpacing = 0.25.sp
            )
        }
    }
}

@Composable
private fun HeartButton(
    pulse: Float,
    scale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(226.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(214.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                }
                .background(Color(0xFFD85C87).copy(alpha = 0.10f), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.46f), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(174.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = 22.dp,
                    shape = CircleShape,
                    ambientColor = Rose.copy(alpha = 0.30f),
                    spotColor = Rose.copy(alpha = 0.36f)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFF49FBA), Color(0xFFD85C87))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.70f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "♥",
                    color = Color.White,
                    fontSize = 55.sp,
                    lineHeight = 58.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "НАЖМИ",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.2.sp
                )
            }
        }
    }
}

@Composable
private fun ComplimentCard(compliment: String?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.82f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 132.dp)
                .padding(horizontal = 22.dp, vertical = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "ОДНО МАЛЕНЬКОЕ НАПОМИНАНИЕ",
                color = Rose,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.35.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedContent(
                targetState = compliment,
                transitionSpec = { fadeIn(tween(360)) togetherWith fadeOut(tween(180)) },
                label = "compliment-text"
            ) { message ->
                Text(
                    text = message ?: "Нажми на сердечко — здесь спрятаны тёплые слова именно для тебя.",
                    color = Ink,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun BackgroundSparkles(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val softWhite = Color.White.copy(alpha = 0.48f)
        val softRose = Color(0xFFF2A7C0).copy(alpha = 0.28f)
        drawCircle(softWhite, radius = 115.dp.toPx(), center = Offset(size.width * 0.05f, size.height * 0.28f))
        drawCircle(softRose, radius = 90.dp.toPx(), center = Offset(size.width * 0.96f, size.height * 0.68f))
        drawCircle(softWhite, radius = 58.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.18f))

        val dots = listOf(
            Offset(0.16f, 0.18f), Offset(0.82f, 0.30f), Offset(0.12f, 0.70f),
            Offset(0.88f, 0.82f), Offset(0.72f, 0.12f), Offset(0.30f, 0.84f),
            Offset(0.93f, 0.48f), Offset(0.06f, 0.48f)
        )
        dots.forEachIndexed { index, point ->
            val radius = if (index % 2 == 0) 2.5.dp.toPx() else 1.7.dp.toPx()
            drawCircle(
                color = if (index % 2 == 0) softWhite else softRose,
                radius = radius,
                center = Offset(size.width * point.x, size.height * point.y)
            )
        }
    }
}
