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
}
