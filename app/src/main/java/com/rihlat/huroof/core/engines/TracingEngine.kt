package com.rihlat.huroof.core.engines

import com.rihlat.huroof.core.model.AgeGroup
import com.rihlat.huroof.core.model.ArabicLetter
import com.rihlat.huroof.core.model.StrokePoint
import kotlin.math.hypot

data class TracingEvaluation(
    val hitCheckpoints: Set<Pair<Int, Int>>,
    val totalCheckpoints: Int,
    val coverageRatio: Float,
    val isComplete: Boolean,
    val starsEarned: Int,
    val nextTargetKey: Pair<Int, Int>?
)

/**
 * Geometric tracing validator with sequential guidance:
 * - Expands each letter stroke into ordered checkpoints (stroke 0 -> stroke 1 -> dots).
 * - Highlights the exact NEXT checkpoint to guide proper Arabic writing direction.
 * - Keeps age-adaptive forgiving hit-testing so young kids stay encouraged.
 */
object TracingEngine {

    private const val BASE_TOLERANCE = 0.11f

    fun toleranceFor(ageGroup: AgeGroup): Float = BASE_TOLERANCE * ageGroup.tracingToleranceFactor

    fun expandCheckpoints(letter: ArabicLetter): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Int, Int>>()
        letter.strokes.forEachIndexed { strokeIdx, stroke ->
            if (stroke.isDot || stroke.points.size <= 1) {
                result.add(strokeIdx to 0)
            } else {
                for (i in stroke.points.indices) {
                    result.add(strokeIdx to i)
                }
            }
        }
        return result
    }

    fun checkpointPosition(letter: ArabicLetter, key: Pair<Int, Int>): StrokePoint? {
        val stroke = letter.strokes.getOrNull(key.first) ?: return null
        return stroke.points.getOrNull(key.second)
    }

    fun nextTargetCheckpoint(
        letter: ArabicLetter,
        hitCheckpoints: Set<Pair<Int, Int>>
    ): Pair<Int, Int>? {
        return expandCheckpoints(letter).firstOrNull { it !in hitCheckpoints }
    }

    fun hitTest(
        letter: ArabicLetter,
        normalizedTouch: StrokePoint,
        alreadyHit: Set<Pair<Int, Int>>,
        ageGroup: AgeGroup
    ): Set<Pair<Int, Int>> {
        val tol = toleranceFor(ageGroup)
        val ordered = expandCheckpoints(letter)
        val updated = alreadyHit.toMutableSet()

        // Prefer sequential progression: allow hitting the next target or already-reached stroke
        val nextKey = ordered.firstOrNull { it !in updated }
        if (nextKey != null) {
            val stroke = letter.strokes.getOrNull(nextKey.first)
            val pt = stroke?.points?.getOrNull(nextKey.second)
            if (stroke != null && pt != null) {
                val dist = hypot(normalizedTouch.x - pt.x, normalizedTouch.y - pt.y)
                val radius = if (stroke.isDot) tol * 1.35f else tol * 1.15f
                if (dist <= radius) {
                    updated.add(nextKey)
                    return updated
                }
            }
        }

        // Gentle fallback for younger kids: allow nearby checkpoints on the SAME active stroke
        val activeStrokeIdx = nextKey?.first ?: return updated
        val stroke = letter.strokes.getOrNull(activeStrokeIdx) ?: return updated
        stroke.points.forEachIndexed { ptIdx, pt ->
            val key = activeStrokeIdx to ptIdx
            if (key !in updated) {
                val dist = hypot(normalizedTouch.x - pt.x, normalizedTouch.y - pt.y)
                val radius = if (stroke.isDot) tol * 1.25f else tol
                if (dist <= radius) {
                    updated.add(key)
                }
            }
        }
        return updated
    }

    fun evaluate(
        letter: ArabicLetter,
        hitCheckpoints: Set<Pair<Int, Int>>
    ): TracingEvaluation {
        val all = expandCheckpoints(letter)
        val total = all.size.coerceAtLeast(1)
        val matched = hitCheckpoints.count { it in all }
        val coverage = matched.toFloat() / total.toFloat()
        val isComplete = coverage >= 0.72f
        val stars = StarsRewardEngine.calculateTracingStars(
            coverageRatio = coverage,
            pathAccuracyRatio = if (isComplete) 1f else coverage
        )
        return TracingEvaluation(
            hitCheckpoints = hitCheckpoints,
            totalCheckpoints = total,
            coverageRatio = coverage,
            isComplete = isComplete,
            starsEarned = stars,
            nextTargetKey = all.firstOrNull { it !in hitCheckpoints }
        )
    }
}
