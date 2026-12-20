package com.rihlat.huroof

import com.rihlat.huroof.core.model.CurriculumData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumDataTest {

    @Test
    fun containsAll28ArabicLettersAnd10Stages() {
        assertEquals(28, CurriculumData.letters.size)
        assertEquals(10, CurriculumData.stages.size)
        assertTrue(CurriculumData.letters.all { it.strokes.isNotEmpty() })
        val uniqueIds = CurriculumData.letters.map { it.id }.toSet()
        assertEquals(28, uniqueIds.size)
    }
}
