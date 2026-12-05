package com.lovebutton.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lovebutton.app.data.ComplimentEntry
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryCalendarDialog(
    history: List<ComplimentEntry>,
    favorites: List<String>,
    palette: LovePalette,
    onRemoveFavorite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMonth by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showFavorites by remember { mutableStateOf(false) }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("LLLL yyyy", Locale.forLanguageTag("ru")) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM", Locale("ru")) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .widthIn(max = 390.dp).heightIn(max = 700.dp),
            shape = RoundedCornerShape(26.dp),
            color = palette.backgroundTop,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp)
            ) {
                Text(
                    "Наши тёплые моменты",
                    color = palette.deepAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 21.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showFavorites = false }) {
                        Text("Календарь", color = if (!showFavorites) palette.accent else palette.text.copy(alpha = 0.65f))
                    }
                    TextButton(onClick = { showFavorites = true }) {
                        Text("Избранное ♥", color = if (showFavorites) palette.accent else palette.text.copy(alpha = 0.65f))
                    }
                }

                if (showFavorites) {
                    if (favorites.isEmpty()) {
                        Text(
                            "Здесь будут комплименты, которые захочется сохранить. Нажми на сердечко в карточке комплимента.",
                            color = palette.text,
                            lineHeight = 22.sp
                        )
                    } else {
                        favorites.forEach { favorite ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(favorite, color = palette.text, modifier = Modifier.weight(1f), lineHeight = 21.sp)
                                TextButton(onClick = { onRemoveFavorite(favorite) }) {
                                    Text("♥", color = palette.accent)
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            selectedMonth = selectedMonth.minusMonths(1)
                            selectedDate = selectedMonth
                        }) { Text("‹", fontSize = 25.sp, color = palette.accent) }
                        Text(
                            monthFormatter.format(selectedMonth).replaceFirstChar { it.uppercase() },
                            color = palette.deepAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = {
                            selectedMonth = selectedMonth.plusMonths(1)
                            selectedDate = selectedMonth
                        }) { Text("›", fontSize = 25.sp, color = palette.accent) }
                    }

                    Row(Modifier.fillMaxWidth()) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { day ->
                            Text(day, color = palette.text.copy(alpha = 0.65f), fontSize = 11.sp,
                                textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        }
                    }

                    val offset = selectedMonth.dayOfWeek.value - 1
                    val cells = buildList<Int?> {
                        repeat(offset) { add(null) }
                        (1..selectedMonth.lengthOfMonth()).forEach { add(it) }
                        while (size % 7 != 0) add(null)
                    }
                    cells.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val date = selectedMonth.withDayOfMonth(day)
                                    val hasCompliments = history.any { it.localDate() == date }
                                    val selected = selectedDate == date
                                    Box(
                                        modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    selected -> palette.accent
                                                    hasCompliments -> palette.softAccent.copy(alpha = 0.35f)
                                                    else -> palette.backgroundMiddle.copy(alpha = 0.35f)
                                                }
                                            )
                                            .clickable { selectedDate = date },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(day.toString(), color = if (selected) Color.White else palette.text, fontSize = 13.sp)
                                            if (hasCompliments) {
                                                Text("✓", color = if (selected) Color.White else palette.accent, fontSize = 9.sp, lineHeight = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Комплименты за ${dateFormatter.format(selectedDate)}", color = palette.deepAccent, fontWeight = FontWeight.SemiBold)
                    val entries = history.filter { it.localDate() == selectedDate }.sortedBy { it.timestampMillis }
                    if (entries.isEmpty()) {
                        Text(
                            "В этот день комплиментов пока нет. Но это легко исправить ❤️",
                            color = palette.text.copy(alpha = 0.78f),
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 7.dp)
                        )
                    } else {
                        entries.forEach { entry ->
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.backgroundMiddle.copy(alpha = 0.55f))
                                    .padding(11.dp)
                            ) {
                                val time = Instant.ofEpochMilli(entry.timestampMillis)
                                    .atZone(ZoneId.systemDefault()).format(timeFormatter)
                                Text(time, color = palette.accent, fontSize = 11.sp)
                                Text(entry.text, color = palette.text, lineHeight = 20.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) { Text("Закрыть", color = Color.White) }
            }
        }
    }
}
