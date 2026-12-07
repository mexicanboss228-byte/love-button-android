package com.lovebutton.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lovebutton.app.ui.theme.LoveButtonTheme
import kotlinx.coroutines.delay

private val Rose = Color(0xFFD85C87)
private val DeepRose = Color(0xFF9F4265)
private val Ink = Color(0xFF66384A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoveButtonTheme {
                var showIntro by rememberSaveable { mutableStateOf(true) }
                AudioExperience(showSettingsButton = !showIntro) {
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
        heartScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.50f, stiffness = 320f))
        delay(100)
        messageAlpha.animateTo(1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        delay(100)
        loveAlpha.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        delay(1150)
        screenAlpha.animateTo(0f, animationSpec = tween(380))
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF8F5), Color(0xFFFFEEF1), Color(0xFFFFE5ED))))
            .safeDrawingPadding()
    ) {
        Image(
            painter = painterResource(R.drawable.bg_gentle_art),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFF8F5).copy(alpha = 0.22f),
                        Color(0xFFFFEEF1).copy(alpha = 0.40f),
                        Color(0xFFFFE5ED).copy(alpha = 0.52f)
                    )
                )
            )
        )
        BackgroundSparkles(Modifier.fillMaxSize())
        Column(
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(204.dp).graphicsLayer {
                    scaleX = heartScale.value * pulse
                    scaleY = heartScale.value * pulse
                }.background(Rose.copy(alpha = 0.09f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(154.dp)
                        .shadow(18.dp, CircleShape, ambientColor = Rose.copy(alpha = 0.24f), spotColor = Rose.copy(alpha = 0.30f))
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFF49FBA), Color(0xFFD85C87))))
                        .border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.heart_gentle),
                        contentDescription = null,
                        modifier = Modifier.size(142.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Spacer(Modifier.height(30.dp))
            Text(
                "это приложение\nсделано только для тебя!",
                modifier = Modifier.graphicsLayer {
                    alpha = messageAlpha.value
                    translationY = (1f - messageAlpha.value) * 16.dp.toPx()
                },
                color = Ink, fontFamily = FontFamily.Serif, fontSize = 23.sp,
                lineHeight = 32.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "С любовью!",
                modifier = Modifier.graphicsLayer {
                    alpha = loveAlpha.value
                    translationY = (1f - loveAlpha.value) * 12.dp.toPx()
                },
                color = DeepRose, fontFamily = FontFamily.Serif, fontSize = 23.sp,
                lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BackgroundSparkles(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val softWhite = Color.White.copy(alpha = 0.48f)
        val softRose = Color(0xFFF2A7C0).copy(alpha = 0.28f)
        drawCircle(softWhite, 115.dp.toPx(), Offset(size.width * 0.05f, size.height * 0.28f))
        drawCircle(softRose, 90.dp.toPx(), Offset(size.width * 0.96f, size.height * 0.68f))
        drawCircle(softWhite, 58.dp.toPx(), Offset(size.width * 0.90f, size.height * 0.18f))
        val dots = listOf(
            Offset(0.16f, 0.18f), Offset(0.82f, 0.30f), Offset(0.12f, 0.70f),
            Offset(0.88f, 0.82f), Offset(0.72f, 0.12f), Offset(0.30f, 0.84f),
            Offset(0.93f, 0.48f), Offset(0.06f, 0.48f)
        )
        dots.forEachIndexed { index, point ->
            drawCircle(
                color = if (index % 2 == 0) softWhite else softRose,
                radius = if (index % 2 == 0) 2.5.dp.toPx() else 1.7.dp.toPx(),
                center = Offset(size.width * point.x, size.height * point.y)
            )
        }
    }
}
