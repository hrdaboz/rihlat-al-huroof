package com.rihlat.huroof.core.engines

import com.rihlat.huroof.core.model.CurriculumData
import com.rihlat.huroof.core.model.RewardOutcome

/**
 * Pure, deterministic reward calculation engine:
 * - Never awards 0 stars upon completing an activity (minimum 1 star to avoid frustration).
 * - Preserves the child's BEST stars per stage/letter (never decreases on replay).
 * - Prevents infinite gem farming: bonus gems only granted on first clear or star improvement.
 */
object StarsRewardEngine {

    fun calculateStarsFromAccuracy(accuracyRatio: Float, hintsUsed: Int = 0): Int {
        val clamped = accuracyRatio.coerceIn(0f, 1f)
        val penalty = (hintsUsed * 0.08f).coerceAtMost(0.25f)
        val effective = clamped - penalty
        return when {
            effective >= 0.88f -> 3
            effective >= 0.68f -> 2
            else -> 1
        }
    }

    fun calculateTracingStars(coverageRatio: Float, pathAccuracyRatio: Float): Int {
        val blended = (coverageRatio.coerceIn(0f, 1f) * 0.7f) + (pathAccuracyRatio.coerceIn(0f, 1f) * 0.3f)
        return when {
            blended >= 0.85f -> 3
            blended >= 0.60f -> 2
            else -> 1
        }
    }

    fun computeOutcome(
        stageNumber: Int,
        starsEarned: Int,
        previousBestStars: Int,
        totalStarsBefore: Int
    ): RewardOutcome {
        val safeEarned = starsEarned.coerceIn(1, 3)
        val isFirstCompletion = previousBestStars == 0
        val newBest = maxOf(previousBestStars, safeEarned)
        val starsDelta = (newBest - previousBestStars).coerceAtLeast(0)

        // Anti-farming: gems awarded on first completion (base 2 + 1 per star above 1),
        // or +1 gem per star improvement on replay.
        val gemsAwarded = when {
            isFirstCompletion -> 1 + safeEarned // 1★->2, 2★->3, 3★->4
            starsDelta > 0 -> starsDelta        // improving 1★->3★ grants +2
            else -> 0                           // no gem farming on same/lower score
        }

        val totalStarsAfter = totalStarsBefore + starsDelta
        val nextStage = CurriculumData.stages.firstOrNull { it.number == stageNumber + 1 }
        val unlockedNext = if (
            nextStage != null &&
            totalStarsBefore < nextStage.starsRequiredToUnlock &&
            totalStarsAfter >= nextStage.starsRequiredToUnlock
        ) {
            nextStage.number
        } else if (isFirstCompletion && nextStage != null && totalStarsAfter >= nextStage.starsRequiredToUnlock) {
            nextStage.number
        } else {
            null
        }

        return RewardOutcome(
            starsEarned = safeEarned,
            previousBestStars = previousBestStars,
            starsDelta = starsDelta,
            gemsAwarded = gemsAwarded,
            isFirstCompletion = isFirstCompletion,
            unlockedNextStageNumber = unlockedNext
        )
    }

    fun unlockedBadges(totalStars: Int) =
        CurriculumData.badges.filter { totalStars >= it.requiredStars }
}
