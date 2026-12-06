package com.lovebutton.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class WishJarRepositoryTest {
    @Test
    fun repositoryContainsFourCategoriesWithFifteenWishesEach() {
        assertEquals(4, WishJarRepository.categories.size)
        WishJarRepository.categories.forEach { category ->
            assertEquals(15, category.wishes.size)
            assertNotNull(category.title)
            assertFalse(category.id.isBlank())
        }
    }

    @Test
    fun wishTextsAreUniqueAcrossAllCategories() {
        val allWishes = WishJarRepository.categories.flatMap { it.wishes }
        assertEquals(allWishes.size, allWishes.distinct().size)
    }

    @Test
    fun categoryIdsAreStableAndUnique() {
        val ids = WishJarRepository.categories.map { it.id }
        assertEquals(4, ids.distinct().size)
        assertEquals(
            setOf("romance", "together", "cozy", "surprise"),
            ids.toSet()
        )
    }
}
