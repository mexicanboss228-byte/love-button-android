package com.lovebutton.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComplimentRepositoryTest {
    @Test
    fun containsFiftyUniqueNonBlankCompliments() {
        val compliments = ComplimentRepository.all()

        assertEquals(50, compliments.size)
        assertEquals(compliments.size, compliments.toSet().size)
        assertTrue(compliments.all { it.isNotBlank() })
    }

    @Test
    fun nextDoesNotImmediatelyRepeatPreviousCompliment() {
        val previous = ComplimentRepository.all().first()
        val next = ComplimentRepository.next(previous)

        assertNotEquals(previous, next)
        assertFalse(next.isBlank())
    }

    @Test
    fun eachThemeHasItsOwnUniqueNonBlankCompliments() {
        val gentle = ComplimentRepository.all("ROSE")
        val love = ComplimentRepository.all("PEACH")
        val gothic = ComplimentRepository.all("NIGHT")

        listOf(gentle, love, gothic).forEach { themeCompliments ->
            assertEquals(12, themeCompliments.size)
            assertEquals(themeCompliments.size, themeCompliments.toSet().size)
            assertTrue(themeCompliments.all { it.isNotBlank() })
        }
        assertNotEquals(gentle.toSet(), love.toSet())
        assertNotEquals(love.toSet(), gothic.toSet())
        assertNotEquals(gothic.toSet(), gentle.toSet())
    }

    @Test
    fun themedNextDoesNotImmediatelyRepeatPreviousCompliment() {
        val previous = ComplimentRepository.all("NIGHT").first()
        val next = ComplimentRepository.next(previous, "NIGHT")

        assertNotEquals(previous, next)
        assertTrue(ComplimentRepository.all("NIGHT").contains(next))
    }
}
