package com.lovebutton.app.data

import android.content.Context
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Base64
import kotlin.random.Random

data class ComplimentEntry(
    val timestampMillis: Long,
    val text: String
) {
    fun localDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
}

/** Простое локальное кодирование. В приложении нет сетевой отправки этих данных. */
object LocalDataCodec {
    private fun encodeText(value: String): String =
        Base64.getUrlEncoder().withoutPadding()
            .encodeToString(value.toByteArray(StandardCharsets.UTF_8))

    private fun decodeText(value: String): String? =
        runCatching {
            String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8)
        }.getOrNull()

    fun encodeHistory(entries: List<ComplimentEntry>): String =
        entries.joinToString("\n") { "${it.timestampMillis}|${encodeText(it.text)}" }

    fun decodeHistory(value: String): List<ComplimentEntry> =
        value.lineSequence().mapNotNull { line ->
            val separator = line.indexOf('|')
            if (separator <= 0 || separator == line.lastIndex) return@mapNotNull null
            val timestamp = line.substring(0, separator).toLongOrNull() ?: return@mapNotNull null
            val text = decodeText(line.substring(separator + 1))?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            ComplimentEntry(timestamp, text)
        }.toList()

    fun encodeTexts(values: Collection<String>): String =
        values.distinct().joinToString("\n") { encodeText(it) }

    fun decodeTexts(value: String): List<String> =
        value.lineSequence().mapNotNull(::decodeText).filter { it.isNotBlank() }.distinct().toList()
}

class LocalLoveStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "love_button_local_data",
        Context.MODE_PRIVATE
    )

    fun loadHistory(): List<ComplimentEntry> =
        LocalDataCodec.decodeHistory(preferences.getString(KEY_HISTORY, "").orEmpty())

    fun appendHistory(entry: ComplimentEntry) {
        val updated = loadHistory() + entry
        preferences.edit().putString(KEY_HISTORY, LocalDataCodec.encodeHistory(updated)).apply()
    }

    fun clearHistory() {
        preferences.edit().remove(KEY_HISTORY).apply()
    }

    fun loadFavorites(): List<String> =
        LocalDataCodec.decodeTexts(preferences.getString(KEY_FAVORITES, "").orEmpty())

    fun saveFavorites(values: Collection<String>) {
        preferences.edit().putString(KEY_FAVORITES, LocalDataCodec.encodeTexts(values)).apply()
    }

    fun loadTheme(): String = preferences.getString(KEY_THEME, "ROSE").orEmpty()

    fun saveTheme(value: String) {
        preferences.edit().putString(KEY_THEME, value).apply()
    }

    /** Возвращает true, когда пришло время показать редкий сюрприз. */
    fun registerComplimentForSurprise(): Boolean {
        val count = preferences.getInt(KEY_SURPRISE_COUNT, 0) + 1
        val threshold = preferences.getInt(KEY_SURPRISE_THRESHOLD, 0)
            .takeIf { it in 4..8 } ?: Random.nextInt(5, 9)

        return if (count >= threshold) {
            preferences.edit()
                .putInt(KEY_SURPRISE_COUNT, 0)
                .putInt(KEY_SURPRISE_THRESHOLD, Random.nextInt(5, 9))
                .apply()
            true
        } else {
            preferences.edit()
                .putInt(KEY_SURPRISE_COUNT, count)
                .putInt(KEY_SURPRISE_THRESHOLD, threshold)
                .apply()
            false
        }
    }

    fun surpriseProgress(): Pair<Int, Int> {
        val threshold = preferences.getInt(KEY_SURPRISE_THRESHOLD, 0)
            .takeIf { it in 4..8 } ?: 6
        val count = preferences.getInt(KEY_SURPRISE_COUNT, 0).coerceIn(0, threshold - 1)
        return count to threshold
    }

    fun resetSurpriseCycle() {
        preferences.edit()
            .putInt(KEY_SURPRISE_COUNT, 0)
            .putInt(KEY_SURPRISE_THRESHOLD, Random.nextInt(5, 9))
            .apply()
    }

    private companion object {
        const val KEY_HISTORY = "compliment_history"
        const val KEY_FAVORITES = "favorite_compliments"
        const val KEY_THEME = "selected_theme"
        const val KEY_SURPRISE_COUNT = "surprise_count"
        const val KEY_SURPRISE_THRESHOLD = "surprise_threshold"
    }
}
