package com.lovebutton.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.window.Dialog
import com.lovebutton.app.data.ComplimentEntry

@Composable
fun MessageDialog(title: String, message: String, palette: LovePalette, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.backgroundTop,
        title = { Text(title, color = palette.deepAccent, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center) },
        text = { Text(message, color = palette.text, fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 25.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть", color = palette.accent) } }
    )
}

@Composable
fun HugDialog(
    palette: LovePalette,
    onHugAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "hug-embrace-animation")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "hug-breathing"
    )
    val sway by transition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(1250), RepeatMode.Reverse),
        label = "hug-sway"
    )
    val sparkleAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "hug-sparkles"
    )

    LaunchedEffect(Unit) {
        onHugAgain()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.backgroundTop,
        title = {
            Text(
                "Обнимашки для тебя",
                color = palette.deepAccent,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(144.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .background(palette.accent.copy(alpha = 0.13f), CircleShape)
                            .border(1.dp, palette.softAccent.copy(alpha = 0.56f), CircleShape)
                    )
                    Image(
                        painter = painterResource(R.drawable.hug_embrace),
                        contentDescription = "Два силуэта нежно обнимают друг друга",
                        modifier = Modifier.size(150.dp).graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            rotationZ = sway
                        },
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        "✦",
                        color = palette.accent.copy(alpha = sparkleAlpha),
                        fontSize = 22.sp,
                        modifier = Modifier.align(Alignment.TopStart).offset(x = 12.dp, y = 16.dp)
                    )
                    Text(
                        "♡",
                        color = palette.accent.copy(alpha = sparkleAlpha),
                        fontSize = 25.sp,
                        modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-8).dp, y = (-14).dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Иди сюда, солнышко. Крепко-крепко обнимаю тебя и никуда не отпускаю. ♡",
                    color = palette.text,
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Почувствуй мои объятия. Я рядом.",
                    color = palette.deepAccent.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = onHugAgain) {
                    Text("Ещё обними", color = palette.deepAccent)
                }
                TextButton(onClick = onDismiss) {
                    Text("Обнимаю в ответ ♡", color = palette.accent)
                }
            }
        }
    )
}

@Composable
fun WhenDialog(palette: LovePalette, onChoose: (String, String) -> Unit, onDismiss: () -> Unit) {
    val moments = listOf(
        "Когда грустно" to "Пожалуйста, помни: тебе не нужно притворяться сильной каждую минуту. Я рядом, я верю в тебя и очень хочу, чтобы ты улыбнулась. ♡",
        "Когда скучаешь" to "Закрой на секунду глаза и представь мои объятия. Расстояние разделяет города, но не делает мою любовь меньше.",
        "Когда сомневаешься в себе" to "Посмотри на себя чуть добрее. Ты гораздо прекраснее, сильнее и ценнее, чем иногда думаешь.",
        "Когда нужен отдых" to "Ты не обязана всё успевать и со всем справляться. Можно выдохнуть, отдохнуть и просто побыть собой.",
        "Когда хочется любви" to "Я люблю тебя не за идеальность, а за то, что ты — это ты. Моё любимое солнышко."
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.backgroundTop,
        title = { Text("Открой, когда…", color = palette.deepAccent, fontFamily = FontFamily.Serif) },
        text = {
            Column {
                Text("Выбери момент — здесь есть слова именно для него.", color = palette.text, fontSize = 13.sp)
                moments.forEach { (title, message) ->
                    TextButton(onClick = { onChoose(title, message) }, modifier = Modifier.fillMaxWidth()) {
                        Text(title, color = palette.accent)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Назад", color = palette.accent) } }
    )
}

@Composable
fun ThemeSelectionDialog(current: LovePalette, onSelect: (LovePalette) -> Unit, onDismiss: () -> Unit) {
    var selected by remember(current) { mutableStateOf(current) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.96f),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = current.backgroundTop),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 17.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Выбери настроение",
                    modifier = Modifier.fillMaxWidth(),
                    color = current.deepAccent,
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Оформление можно будет сменить в любой момент.",
                    modifier = Modifier.fillMaxWidth(),
                    color = current.text.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                LovePalette.values().forEach { option ->
                    val isSelected = option == selected
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(option.backgroundTop, option.backgroundMiddle, option.backgroundBottom)
                                )
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) option.accent else option.softAccent.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selected = option }
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(width = 72.dp, height = 52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(option.backgroundTop, option.backgroundMiddle, option.backgroundBottom)
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "♡",
                                color = option.accent,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                option.title,
                                color = option.text,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp
                            )
                            Text(
                                option.subtitle,
                                color = option.text.copy(alpha = 0.74f),
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                        Text(
                            if (isSelected) "✓" else "♡",
                            color = option.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Отмена", color = current.accent)
                    }
                    Button(
                        onClick = { onSelect(selected) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = selected.accent)
                    ) {
                        Text("Применить", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DebugDialog(
    historyCount: Int,
    favoriteCount: Int,
    surpriseProgress: Pair<Int, Int>,
    palette: LovePalette,
    onOpenFeature: (String) -> Unit,
    onClearHistory: () -> Unit,
    onResetSurprise: () -> Unit,
    onDismiss: () -> Unit
) {
    val actions = listOf(
        "Проверить календарь" to "calendar",
        "Проверить личное послание" to "personal",
        "Проверить объятие" to "hug",
        "Проверить сюрприз" to "surprise",
        "Проверить секретное сердечко" to "secret",
        "Проверить «Открой, когда…»" to "when",
        "Открыть выбор оформления" to "themes"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.backgroundTop,
        title = { Text("Диагностика Love Button", color = palette.deepAccent) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text("Записей в календаре: $historyCount", color = palette.text)
                Text("Избранное: $favoriteCount", color = palette.text)
                Text("До сюрприза: ${surpriseProgress.first} из ${surpriseProgress.second}", color = palette.text, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                actions.forEach { (label, action) ->
                    TextButton(onClick = { onOpenFeature(action) }, modifier = Modifier.fillMaxWidth()) { Text(label, color = palette.accent) }
                }
                TextButton(onClick = onResetSurprise, modifier = Modifier.fillMaxWidth()) { Text("Сбросить интервал сюрприза", color = palette.deepAccent) }
                TextButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth()) { Text("Очистить календарь", color = Color(0xFFB34358)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово", color = palette.accent) } }
    )
}

@Composable
fun ClearHistoryDialog(palette: LovePalette, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.backgroundTop,
        title = { Text("Очистить календарь?", color = palette.deepAccent) },
        text = { Text("Все сохранённые отметки и тексты комплиментов из календаря будут удалены. Избранное останется.", color = palette.text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Очистить", color = Color(0xFFB34358)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = palette.accent) } }
    )
}
