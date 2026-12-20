package com.rihlat.huroof

import com.rihlat.huroof.core.model.CompanionCatalog
import com.rihlat.huroof.core.model.CurriculumData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionCatalogTest {

    @Test
    fun hasThreeMascotsAndValidShopItems() {
        assertEquals(3, CompanionCatalog.mascots.size)
        assertTrue(CompanionCatalog.shopItems.all { it.costGems > 0 })
        assertEquals(CompanionCatalog.shopItems.size, CompanionCatalog.shopItems.map { it.id }.toSet().size)
    }

    @Test
    fun dotsChallengesReferenceValidLettersAndZones() {
        val validIds = CurriculumData.letters.map { it.id }.toSet()
        val validZones = setOf("above", "inside", "below")
        assertTrue(CompanionCatalog.dotsChallenges.isNotEmpty())
        assertTrue(CompanionCatalog.dotsChallenges.all { it.letterId in validIds })
        assertTrue(CompanionCatalog.dotsChallenges.all { it.correctZone in validZones })
        assertTrue(CompanionCatalog.dotsChallenges.all { it.requiredDots in 1..3 })
    }

    @Test
    fun distractorsNeverIncludeTargetLetter() {
        val distractors = CompanionCatalog.distractorsFor("ba", count = 3)
        assertEquals(3, distractors.size)
        assertFalse(distractors.any { it.id == "ba" })
    }
}
