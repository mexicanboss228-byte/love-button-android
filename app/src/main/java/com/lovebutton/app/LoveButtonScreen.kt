package com.lovebutton.app

import android.os.SystemClock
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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

private const val APP_VERSION_LABEL = "1.3.0"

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

    val haptic = LocalHapticFeedback.current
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

    fun openDebugFeature(action: String) {
        when (action) {
            "calendar" -> activeDialog = ActiveDialog.CALENDAR
            "personal" -> openMessage(
                "Для тебя, Диана ♡",
                "Диана, солнышко моё любимое, я очень тебя люблю!!"
            )
            "hug" -> activeDialog = ActiveDialog.HUG
            "surprise" -> openSurprise()
            "secret" -> openSecret()
            "when" -> activeDialog = ActiveDialog.WHEN
            "themes" -> activeDialog = ActiveDialog.THEMES
        }
    }

    fun onComplimentPressed() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
            favorites.remove(current)
        } else {
            favorites.add(current)
        }
        store.saveFavorites(favorites)
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(palette.backgroundTop, palette.backgroundMiddle, palette.backgroundBottom)))
            .safeDrawingPadding()
    ) {
        Image(
            painter = painterResource(palette.backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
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

        Image(
            painter = painterResource(palette.heartRes),
            contentDescription = "Личное послание для Дианы",
            modifier = Modifier.align(Alignment.Center).offset(y = (-178).dp)
                .size(82.dp).graphicsLayer { alpha = 0.36f }
                .clickable {
                    openMessage("Для тебя, Диана", "Диана, солнышко моё любимое, я очень тебя люблю!!")
                },
            contentScale = ContentScale.Fit
        )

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
                onClick = { activeDialog = ActiveDialog.HUG },
                modifier = Modifier.height(44.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(palette.heartRes),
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
                    "с любовью, просто так ♡",
                    color = palette.deepAccent.copy(alpha = 0.72f),
                    fontFamily = FontFamily.Serif,
                    fontSize = 12.sp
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
        ActiveDialog.HUG -> HugDialog(palette) { activeDialog = ActiveDialog.NONE }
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
    Box(modifier = modifier.size(236.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier.size(224.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }
                .background(palette.accent.copy(alpha = 0.16f), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.48f), CircleShape)
        )
        Image(
            painter = painterResource(palette.heartRes),
            contentDescription = "Получить комплимент",
            modifier = Modifier.size(220.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clickable(onClick = onClick),
            contentScale = ContentScale.Fit
        )
        Text(
            "НАЖМИ",
            color = palette.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.7.sp,
            modifier = Modifier.align(Alignment.Center).offset(y = 43.dp)
                .clickable(onClick = onClick)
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
    Canvas(modifier = modifier) {
        drawCircle(Color.White.copy(alpha = 0.20f), radius = 115.dp.toPx(), center = Offset(size.width * 0.05f, size.height * 0.28f))
        drawCircle(palette.softAccent.copy(alpha = 0.15f), radius = 90.dp.toPx(), center = Offset(size.width * 0.96f, size.height * 0.68f))
        drawCircle(Color.White.copy(alpha = 0.16f), radius = 58.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.18f))
        val points = listOf(
            Offset(0.16f, 0.18f), Offset(0.82f, 0.30f), Offset(0.12f, 0.70f),
            Offset(0.88f, 0.82f), Offset(0.72f, 0.12f), Offset(0.30f, 0.84f),
            Offset(0.93f, 0.48f), Offset(0.06f, 0.48f)
        )
        points.forEachIndexed { index, point ->
            drawCircle(
                color = if (index % 2 == 0) Color.White.copy(alpha = 0.36f) else palette.softAccent.copy(alpha = 0.28f),
                radius = if (index % 2 == 0) 2.5.dp.toPx() else 1.7.dp.toPx(),
                center = Offset(size.width * point.x, size.height * point.y)
            )
        }
    }
}
