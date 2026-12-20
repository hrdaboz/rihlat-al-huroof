package com.rihlat.huroof

import com.rihlat.huroof.core.engines.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    @Test
    fun incrementsOnConsecutiveDayAndKeepsSameDay() {
        assertEquals(3, StreakCalculator.nextStreak("2026-12-20", "2026-12-20", 3))
        assertEquals(4, StreakCalculator.nextStreak("2026-12-19", "2026-12-20", 3))
    }

    @Test
    fun appliesGraceFreezeForTwoDayGapAndResetsAfterThreeDays() {
        assertEquals(5, StreakCalculator.nextStreak("2026-12-18", "2026-12-20", 5))
        assertEquals(1, StreakCalculator.nextStreak("2026-12-10", "2026-12-20", 5))
    }
}
