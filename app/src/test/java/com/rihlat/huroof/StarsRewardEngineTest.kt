package com.rihlat.huroof

import com.rihlat.huroof.core.engines.StarsRewardEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StarsRewardEngineTest {

    @Test
    fun neverAwardsZeroStarsOnCompletion() {
        assertEquals(1, StarsRewardEngine.calculateStarsFromAccuracy(0.0f))
        assertEquals(1, StarsRewardEngine.calculateStarsFromAccuracy(0.3f, hintsUsed = 5))
    }

    @Test
    fun awardsThreeStarsForHighAccuracy() {
        assertEquals(3, StarsRewardEngine.calculateStarsFromAccuracy(0.95f))
        assertEquals(2, StarsRewardEngine.calculateStarsFromAccuracy(0.75f))
    }

    @Test
    fun preventsGemFarmingOnReplayWithoutImprovement() {
        val firstClear = StarsRewardEngine.computeOutcome(
            stageNumber = 1,
            starsEarned = 2,
            previousBestStars = 0,
            totalStarsBefore = 0
        )
        assertTrue(firstClear.isFirstCompletion)
        assertEquals(2, firstClear.starsDelta)
        assertEquals(3, firstClear.gemsAwarded)

        val sameReplay = StarsRewardEngine.computeOutcome(
            stageNumber = 1,
            starsEarned = 2,
            previousBestStars = 2,
            totalStarsBefore = 2
        )
        assertEquals(0, sameReplay.starsDelta)
        assertEquals(0, sameReplay.gemsAwarded)

        val improvedReplay = StarsRewardEngine.computeOutcome(
            stageNumber = 1,
            starsEarned = 3,
            previousBestStars = 2,
            totalStarsBefore = 2
        )
        assertEquals(1, improvedReplay.starsDelta)
        assertEquals(1, improvedReplay.gemsAwarded)
    }
}
