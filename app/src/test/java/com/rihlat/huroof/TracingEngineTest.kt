package com.rihlat.huroof

import com.rihlat.huroof.core.engines.TracingEngine
import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.CurriculumData
import org.junit.Assert.assertTrue
import org.junit.Test

class TracingEngineTest {

    @Test
    fun toddlerHasWiderToleranceThanChampion() {
        assertTrue(
            TracingEngine.toleranceFor(AgeGroup.TODDLER) >
                TracingEngine.toleranceFor(AgeGroup.EXPLORER)
        )
        assertTrue(
            TracingEngine.toleranceFor(AgeGroup.EXPLORER) >
                TracingEngine.toleranceFor(AgeGroup.CHAMPION)
        )
    }

    @Test
    fun hittingAllWaypointsCompletesLetterWithThreeStars() {
        val dal = CurriculumData.letterById("dal")
        var hit = emptySet<Pair<Int, Int>>()
        dal.strokes.forEach { stroke ->
            stroke.points.forEach { pt ->
                hit = TracingEngine.hitTest(dal, pt, hit, AgeGroup.EXPLORER)
            }
        }
        val eval = TracingEngine.evaluate(dal, hit)
        assertTrue(eval.isComplete)
        assertTrue(eval.starsEarned == 3)
        assertTrue(eval.nextTargetKey == null)
    }

    @Test
    fun tracksNextTargetCheckpointSequentially() {
        val ba = CurriculumData.letterById("ba")
        val first = TracingEngine.nextTargetCheckpoint(ba, emptySet())
        assertTrue(first == (0 to 0))
        val second = TracingEngine.nextTargetCheckpoint(ba, setOf(0 to 0))
        assertTrue(second == (0 to 1))
    }
}
