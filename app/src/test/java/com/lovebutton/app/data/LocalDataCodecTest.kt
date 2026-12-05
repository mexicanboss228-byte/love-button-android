package com.lovebutton.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class LocalDataCodecTest {
    @Test
    fun historyRoundTripPreservesRussianTextAndSeparators() {
        val entries = listOf(
            ComplimentEntry(1_700_000_000_000L, "Диана, ты прекрасна ❤️"),
            ComplimentEntry(1_700_000_001_000L, "Фраза с | вертикальной чертой и переносом\nстроки")
        )

        assertEquals(entries, LocalDataCodec.decodeHistory(LocalDataCodec.encodeHistory(entries)))
    }

    @Test
    fun malformedHistoryRowsAreIgnored() {
        val encoded = LocalDataCodec.encodeHistory(
            listOf(ComplimentEntry(1_700_000_000_000L, "Всё хорошо"))
        )

        assertEquals(1, LocalDataCodec.decodeHistory("broken-row\n$encoded").size)
    }

    @Test
    fun favoritesRoundTripAndRemoveDuplicates() {
        val favorites = listOf("Нежный комплимент", "Люблю тебя ❤️", "Нежный комплимент")

        assertEquals(
            listOf("Нежный комплимент", "Люблю тебя ❤️"),
            LocalDataCodec.decodeTexts(LocalDataCodec.encodeTexts(favorites))
        )
    }

    @Test
    fun historyEntryUsesRequestedTimeZoneForCalendarDate() {
        val entry = ComplimentEntry(1_700_000_000_000L, "Комплимент")
        assertEquals(
            LocalDate.of(2023, 11, 14),
            entry.localDate(ZoneId.of("UTC"))
        )
        assertTrue(LocalDataCodec.decodeHistory("").isEmpty())
    }
}
