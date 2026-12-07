package com.lovebutton.app

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lovebutton.app.data.ComplimentEntry
import com.lovebutton.app.data.ComplimentRepository
import com.lovebutton.app.data.LocalLoveStore
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private const val APP_VERSION_LABEL = "1.6.0"

private enum class ActiveDialog {
    NONE, MESSAGE, HUG, WHEN, CALENDAR, THEMES, DEBUG, CLEAR_HISTORY
}

private val surpriseMessages = listOf(
    "Маленькое напоминание: ты — моё самое любимое совпадение в этой огромной вселенной. ♡",
    "Сегодня у меня для тебя секрет: я всё ещё влюбляюсь в тебя сильнее, чем вчера.",
    "Пусть этот день будет к тебе таким же нежным, какой ты бываешь со мной.",
    "Среди всех возможных чудес я бы снова выбрал встречу с тобой.",
    "Тебе не нужно ничего доказывать, чтобы заслуживать заботу, нежность и любовь."
)

private val secretMessages = listOf(
    "Маленький секрет: даже когда я занят, ты всё равно живёшь в моих мыслях. ♡",
    "Я бы выбрал тебя даже в тысяче других жизней.",
    "У меня есть любимое место в мире. Это там, где ты рядом.",
    "Мне хочется собирать с тобой не только большие события, но и самые обычные дни.",
    "Твоя улыбка — мой любимый маленький беспорядок в голове.",
    "Я надеюсь, ты никогда не забываешь, насколько ты дорога мне.",
    "Если бы можно было сохранить один звук навсегда, я бы сохранил твой смех."
)

private fun vibrateForHug(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return
        val timings = longArrayOf(0, 55, 55, 85, 75, 120)
        val amplitudes = intArrayOf(0, 95, 0, 150, 0, 205)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(180)
        }
    } catch (_: SecurityException) {
        // Вибрация необязательна: приложение продолжает работать, даже если устройство её блокирует.
    }
}


private fun getLovePulseVibrator(context: Context): Vibrator? {
    return try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator?.takeIf { it.hasVibrator() }
    } catch (_: SecurityException) {
        null
    }
}

/**
 * Repeating lub-dub heartbeat: two soft taps followed by a longer resting gap.
 * The waveform is cancelled as soon as the long press ends.
 */
private fun startLoveHeartbeatVibration(vibrator: Vibrator) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0L, 65L, 95L, 95L, 680L)
            val amplitudes = intArrayOf(0, 90, 0, 145, 0)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, 0))
        }
    } catch (_: SecurityException) {
        // Haptics are optional; visual pulse remains available.
    }
}

private fun stopLoveHeartbeatVibration(vibrator: Vibrator) {
    try {
        vibrator.cancel()
    } catch (_: SecurityException) {
        // Ignore devices that block vibration control.
    }
}

@Composable
fun LoveButtonScreen() {
    val context = LocalContext.current
    val store = remember { LocalLoveStore(context) }
    val history = remember {
        mutableStateListOf<ComplimentEntry>().apply { addAll(store.loadHistory()) }
    }
    val favorites = remember {
        mutableStateListOf<String>().apply { addAll(store.loadFavorites()) }
    }

    var palette by remember { mutableStateOf(LovePalette.fromKey(store.loadTheme())) }
    var compliment by remember { mutableStateOf<String?>(null) }
    var activeDialog by remember { mutableStateOf(ActiveDialog.NONE) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }
    var versionTapCount by remember { mutableIntStateOf(0) }
    var lastVersionTap by remember { mutableLongStateOf(0L) }
    var showWishJars by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val buttonScale = remember { Animatable(1f) }
    val pulse by rememberInfiniteTransition(label = "heart-pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart-pulse-scale"
    )

    fun openMessage(title: String, message: String) {
        dialogTitle = title
        dialogMessage = message
        activeDialog = ActiveDialog.MESSAGE
    }

    fun openSurprise() {
        openMessage("Маленький сюрприз для тебя", surpriseMessages.random())
    }

    fun openSecret() {
        openMessage("Только между нами…", secretMessages.random())
    }

    fun openHug() {
        activeDialog = ActiveDialog.HUG
    }

    fun openDebugFeature(action: String) {
        when (action) {
            "calendar" -> activeDialog = ActiveDialog.CALENDAR
            "personal" -> openMessage(
                "Для тебя, Диана ♡",
                "Диана, солнышко моё любимое, я очень тебя люблю!!"
            )
            "hug" -> openHug()
            "surprise" -> openSurprise()
            "secret" -> openSecret()
            "when" -> activeDialog = ActiveDialog.WHEN
            "themes" -> activeDialog = ActiveDialog.THEMES
        }
    }

    fun onComplimentPressed() {
        AudioEvents.play("heart_tap")
        val next = ComplimentRepository.next(compliment, palette.name)
        compliment = next
        val entry = ComplimentEntry(System.currentTimeMillis(), next)
        history.add(entry)
        store.appendHistory(entry)

        if (store.registerComplimentForSurprise() && activeDialog == ActiveDialog.NONE) {
            openSurprise()
        }

        scope.launch {
            buttonScale.animateTo(0.93f, animationSpec = tween(90))
            buttonScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f))
        }
    }

    fun toggleFavorite() {
        val current = compliment ?: return
        if (favorites.contains(current)) {
            AudioEvents.play("favorite_remove")
            favorites.remove(current)
        } else {
            AudioEvents.play("favorite_add")
            favorites.add(current)
        }
        store.saveFavorites(favorites)
    }

    if (showWishJars) {
        WishJarScreen(
            palette = palette,
            store = store,
            onBack = { showWishJars = false }
        )
    } else {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(palette.backgroundTop, palette.backgroundMiddle, palette.backgroundBottom)))
            .safeDrawingPadding()
    ) {
        Crossfade(targetState = palette.backgroundRes, label = "theme-wallpaper") { backgroundRes ->
            Image(
                painter = painterResource(backgroundRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.backgroundTop.copy(alpha = 0.24f),
                        palette.backgroundMiddle.copy(alpha = 0.34f),
                        palette.backgroundBottom.copy(alpha = 0.48f)
                    )
                )
            )
        )
        LoveBackgroundSparkles(Modifier.fillMaxSize(), palette)
        SecretHeartButtons(Modifier.fillMaxSize(), palette, ::openSecret)

        MainTopBar(
            palette = palette,
            onCalendar = { activeDialog = ActiveDialog.CALENDAR },
            onThemes = { activeDialog = ActiveDialog.THEMES }
        )

        Crossfade(targetState = palette.heartRes, label = "theme-heart-decoration") { heartRes ->
            Image(
                painter = painterResource(heartRes),
                contentDescription = "Личное послание для Дианы",
                modifier = Modifier.align(Alignment.Center).offset(y = (-178).dp)
                    .size(82.dp).graphicsLayer { alpha = 0.36f }
                    .clickable {
                        openMessage("Для тебя, Диана", "Диана, солнышко моё любимое, я очень тебя люблю!!")
                    },
                contentScale = ContentScale.Fit
            )
        }

        MainHeartButton(
            pulse = pulse,
            scale = buttonScale.value,
            palette = palette,
            onClick = ::onComplimentPressed,
            modifier = Modifier.align(Alignment.Center).offset(y = (-24).dp)
        )

        Column(
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ComplimentCard(
                compliment = compliment,
                isFavorite = compliment?.let { favorites.contains(it) } == true,
                palette = palette,
                onFavorite = ::toggleFavorite
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = ::openHug,
                modifier = Modifier.height(44.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_hug),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Обними меня", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "♡ когда тебе нужно",
                    color = palette.deepAccent.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { activeDialog = ActiveDialog.WHEN }.padding(5.dp)
                )
                Text(
                    "✧ баночки желаний",
                    color = palette.deepAccent.copy(alpha = 0.82f),
                    fontFamily = FontFamily.Serif,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { showWishJars = true }.padding(5.dp)
                )
            }
        }

        Text(
            text = APP_VERSION_LABEL,
            color = palette.text.copy(alpha = 0.32f),
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp).clickable {
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastVersionTap > 2200L) versionTapCount = 0
                    lastVersionTap = now
                    versionTapCount += 1
                    if (versionTapCount >= 5) {
                        versionTapCount = 0
                        activeDialog = ActiveDialog.DEBUG
                    }
                }
        )
    }

    when (activeDialog) {
        ActiveDialog.MESSAGE -> MessageDialog(dialogTitle, dialogMessage, palette) {
            activeDialog = ActiveDialog.NONE
        }
        ActiveDialog.HUG -> HugDialog(
            palette = palette,
            onHugAgain = { vibrateForHug(context) },
            onDismiss = { activeDialog = ActiveDialog.NONE }
        )
        ActiveDialog.WHEN -> WhenDialog(
            palette = palette,
            onChoose = { title, message -> openMessage(title, message) },
            onDismiss = { activeDialog = ActiveDialog.NONE }
        )
        ActiveDialog.CALENDAR -> HistoryCalendarDialog(
            history = history.toList(),
            favorites = favorites.toList(),
            palette = palette,
            onRemoveFavorite = { favorite ->
                favorites.remove(favorite)
                store.saveFavorites(favorites)
            },
            onDismiss = { activeDialog = ActiveDialog.NONE }
        )
        ActiveDialog.THEMES -> ThemeSelectionDialog(
            current = palette,
            onSelect = { selected ->
                palette = selected
                // Обновляем текст под выбранное настроение, не создавая запись в календаре.
                compliment = ComplimentRepository.all(selected.name).firstOrNull()
                store.saveTheme(selected.name)
                activeDialog = ActiveDialog.NONE
            },
            onDismiss = { activeDialog = ActiveDialog.NONE }
        )
        ActiveDialog.DEBUG -> DebugDialog(
            historyCount = history.size,
            favoriteCount = favorites.size,
            surpriseProgress = store.surpriseProgress(),
            palette = palette,
            onOpenFeature = ::openDebugFeature,
            onClearHistory = { activeDialog = ActiveDialog.CLEAR_HISTORY },
            onResetSurprise = {
                store.resetSurpriseCycle()
                activeDialog = ActiveDialog.NONE
            },
            onDismiss = { activeDialog = ActiveDialog.NONE }
        )
        ActiveDialog.CLEAR_HISTORY -> ClearHistoryDialog(
            palette = palette,
            onConfirm = {
                history.clear()
                store.clearHistory()
                activeDialog = ActiveDialog.NONE
            },
            onDismiss = { activeDialog = ActiveDialog.DEBUG }
        )
        ActiveDialog.NONE -> Unit
    }
    }
}

@Composable
private fun MainTopBar(
    palette: LovePalette,
    onCalendar: () -> Unit,
    onThemes: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().alignTopPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MiniRoundButton("▦", palette, onCalendar)
        Spacer(Modifier.width(6.dp))
        Column(
            modifier = Modifier.weight(1f).padding(top = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("для тебя", color = palette.deepAccent, fontFamily = FontFamily.Serif, fontSize = 37.sp, fontWeight = FontWeight.Medium)
            Text(
                "маленькое напоминание о большой любви",
                color = palette.text.copy(alpha = 0.72f),
                fontSize = 10.sp,
                letterSpacing = 0.2.sp,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.width(6.dp))
        MiniRoundButton("✧", palette, onThemes)
    }
}

private fun Modifier.alignTopPadding(): Modifier = this.padding(top = 20.dp, start = 16.dp, end = 16.dp)

@Composable
private fun MiniRoundButton(label: String, palette: LovePalette, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(42.dp).padding(top = 2.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(palette.card.copy(alpha = 0.84f))
            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = palette.accent, fontSize = 21.sp)
    }
}

@Composable
private fun MainHeartButton(
    pulse: Float,
    scale: Float,
    palette: LovePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }
    var isLongPressActive by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnHold by rememberUpdatedState {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        isLongPressActive = true
    }

    // Keep the heartbeat running only for the lifetime of the long press.
    // LaunchedEffect cancellation also stops it if the composable leaves the screen.
    LaunchedEffect(isLongPressActive) {
        if (isLongPressActive) {
            val vibrator = getLovePulseVibrator(context)
            if (vibrator != null) {
                try {
                    startLoveHeartbeatVibration(vibrator)
                    kotlinx.coroutines.awaitCancellation()
                } finally {
                    stopLoveHeartbeatVibration(vibrator)
                }
            }
        }
    }

    val holdProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (isPressed) 480 else 210,
            easing = FastOutSlowInEasing
        ),
        label = "love-hold-progress"
    )

    val heartbeat = rememberInfiniteTransition(label = "love-hold-heartbeat")
    val holdBeat by heartbeat.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPressed) 390 else 1450,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "love-hold-beat"
    )
    val particleRotation by heartbeat.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "love-particle-orbit"
    )

    Box(
        modifier = modifier.size(236.dp)
            .semantics {
                role = Role.Button
                onClick(label = "Получить комплимент") {
                    currentOnClick()
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            isPressed = false
                            isLongPressActive = false
                        }
                    },
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        currentOnClick()
                    },
                    onLongPress = {
                        AudioEvents.play("heart_pulse")
                        // detectTapGestures suppresses onTap after a long press:
                        // holding never creates a compliment entry.
                        currentOnHold()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val glowRadius = size.minDimension * (0.43f + holdProgress * 0.15f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.softAccent.copy(alpha = 0.38f * holdProgress),
                        palette.accent.copy(alpha = 0.19f * holdProgress),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
        }

        Box(
            modifier = Modifier.size(224.dp)
                .graphicsLayer {
                    val expandedPulse = pulse + holdProgress * 0.045f
                    scaleX = expandedPulse * holdBeat
                    scaleY = expandedPulse * holdBeat
                }
                .background(
                    palette.accent.copy(alpha = 0.16f + holdProgress * 0.12f),
                    CircleShape
                )
                .border(
                    1.dp + (holdProgress * 1.4f).dp,
                    Color.White.copy(alpha = 0.48f + holdProgress * 0.34f),
                    CircleShape
                )
        )

        Canvas(Modifier.fillMaxSize()) {
            if (holdProgress > 0.01f) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val orbit = size.minDimension * (0.405f + holdProgress * 0.065f)
                val particleRadius = (1.3f + holdProgress * 1.8f).dp.toPx()

                for (index in 0 until 12) {
                    val angle = (particleRotation + index * 30f) * (Math.PI.toFloat() / 180f)
                    val point = Offset(
                        x = center.x + cos(angle) * orbit,
                        y = center.y + sin(angle) * orbit
                    )
                    val alpha = 0.82f * holdProgress

                    when (palette) {
                        LovePalette.ROSE -> {
                            rotate(degrees = particleRotation + index * 30f, pivot = point) {
                                drawOval(
                                    color = palette.softAccent.copy(alpha = alpha),
                                    topLeft = Offset(point.x - particleRadius, point.y - particleRadius * 1.8f),
                                    size = androidx.compose.ui.geometry.Size(
                                        particleRadius * 2f,
                                        particleRadius * 3.6f
                                    )
                                )
                            }
                        }
                        LovePalette.NIGHT -> {
                            drawCircle(
                                color = palette.accent.copy(alpha = alpha),
                                radius = particleRadius * 0.72f,
                                center = point
                            )
                            val ray = particleRadius * 2.1f
                            drawLine(
                                color = Color.White.copy(alpha = alpha * 0.78f),
                                start = Offset(point.x - ray, point.y),
                                end = Offset(point.x + ray, point.y),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color.White.copy(alpha = alpha * 0.78f),
                                start = Offset(point.x, point.y - ray),
                                end = Offset(point.x, point.y + ray),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        LovePalette.PEACH -> {
                            drawCircle(
                                color = palette.softAccent.copy(alpha = alpha),
                                radius = particleRadius,
                                center = point
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = alpha * 0.7f),
                                radius = particleRadius * 0.42f,
                                center = point
                            )
                        }
                    }
                }
            }
        }

        Image(
            painter = painterResource(palette.heartRes),
            contentDescription = "Получить комплимент",
            modifier = Modifier.size(220.dp)
                .graphicsLayer {
                    val holdScale = 1f + holdProgress * 0.075f
                    scaleX = scale * holdScale * holdBeat
                    scaleY = scale * holdScale * holdBeat
                },
            contentScale = ContentScale.Fit
        )
        Text(
            "НАЖМИ",
            color = palette.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.7.sp,
            modifier = Modifier.align(Alignment.Center).offset(y = 43.dp)
        )
    }
}

@Composable
private fun ComplimentCard(
    compliment: String?,
    isFavorite: Boolean,
    palette: LovePalette,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 132.dp).padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "ОДНО МАЛЕНЬКОЕ НАПОМИНАНИЕ",
                    color = palette.accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.05.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Image(
                    painter = painterResource(palette.heartRes),
                    contentDescription = if (isFavorite) "Убрать из избранного" else "Добавить в избранное",
                    modifier = Modifier.size(25.dp)
                        .graphicsLayer { alpha = if (isFavorite) 1f else 0.38f }
                        .clickable(enabled = compliment != null, onClick = onFavorite)
                        .padding(start = 2.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(8.dp))
            AnimatedContent(
                targetState = compliment,
                transitionSpec = { fadeIn(tween(360)) togetherWith fadeOut(tween(180)) },
                label = "compliment-text"
            ) { message ->
                Text(
                    text = message ?: "Нажми на сердечко — здесь спрятаны тёплые слова именно для тебя.",
                    color = palette.text,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SecretHeartButtons(modifier: Modifier, palette: LovePalette, onSecret: () -> Unit) {
    Box(modifier) {
        SecretHeart(Modifier.align(Alignment.TopStart).offset(x = 30.dp, y = 172.dp), palette, onSecret)
        SecretHeart(Modifier.align(Alignment.TopEnd).offset(x = (-28).dp, y = 194.dp), palette, onSecret)
        SecretHeart(Modifier.align(Alignment.CenterStart).offset(x = 16.dp, y = 52.dp), palette, onSecret)
        SecretHeart(Modifier.align(Alignment.CenterEnd).offset(x = (-16).dp, y = 96.dp), palette, onSecret)
        SecretHeart(Modifier.align(Alignment.BottomStart).offset(x = 36.dp, y = (-192).dp), palette, onSecret)
        SecretHeart(Modifier.align(Alignment.BottomEnd).offset(x = (-34).dp, y = (-205).dp), palette, onSecret)
    }
}

@Composable
private fun SecretHeart(modifier: Modifier, palette: LovePalette, onClick: () -> Unit) {
    Image(
        painter = painterResource(palette.heartRes),
        contentDescription = "Секретное послание",
        modifier = modifier.size(34.dp).clickable(onClick = onClick)
            .graphicsLayer { alpha = 0.34f },
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun LoveBackgroundSparkles(modifier: Modifier, palette: LovePalette) {
    val transition = rememberInfiniteTransition(label = "floating-theme-particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle-drift"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "particle-shimmer"
    )

    Canvas(modifier = modifier) {
        drawCircle(Color.White.copy(alpha = 0.13f), radius = 115.dp.toPx(), center = Offset(size.width * 0.05f, size.height * 0.28f))
        drawCircle(palette.softAccent.copy(alpha = 0.13f), radius = 90.dp.toPx(), center = Offset(size.width * 0.96f, size.height * 0.68f))
        drawCircle(Color.White.copy(alpha = 0.10f), radius = 58.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.18f))

        for (index in 0 until 24) {
            val x = size.width * (((index * 41) % 97) / 100f + 0.015f)
            val speed = 0.18f + (index % 5) * 0.055f
            val y = size.height * (((index * 17) % 100) / 100f + phase * speed).rem(1.08f)
            val pulseAlpha = (0.25f + shimmer * (0.32f + (index % 3) * 0.12f)).coerceIn(0.18f, 0.82f)
            val point = Offset(x, y)

            when (palette) {
                LovePalette.ROSE -> {
                    rotate(degrees = (index * 19f) % 70f - 35f, pivot = point) {
                        drawOval(
                            color = Color(0xFFFFF1F6).copy(alpha = pulseAlpha),
                            topLeft = Offset(x - 2.2.dp.toPx(), y - 5.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(4.4.dp.toPx(), 10.dp.toPx())
                        )
                    }
                }
                LovePalette.NIGHT -> {
                    drawLine(
                        color = Color(0xFFFF637B).copy(alpha = pulseAlpha),
                        start = Offset(x - 2.dp.toPx(), y + 3.dp.toPx()),
                        end = Offset(x + 2.5.dp.toPx(), y - 3.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                    drawCircle(Color(0xFFFFB8C6).copy(alpha = pulseAlpha * 0.7f), 1.1.dp.toPx(), point)
                }
                LovePalette.PEACH -> {
                    drawCircle(Color(0xFFFFD18B).copy(alpha = pulseAlpha), (1.2f + (index % 3) * 0.5f).dp.toPx(), point)
                    drawCircle(Color.White.copy(alpha = pulseAlpha * 0.55f), 3.dp.toPx(), point)
                }
            }
        }
    }
}
