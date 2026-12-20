package com.rihlat.huroof.core.engines

import kotlin.random.Random

data class ParentalChallenge(
    val left: Int,
    val right: Int,
    val questionAr: String,
    val answer: Int
)

/**
 * Kid-safe Parental Gate (required by Google Play Families Policy & Apple Kids Category):
 * Combines a multiplication problem (too hard for ages 3-8) + failed-attempt cooldown.
 */
class ParentalGateEngine(
    private val random: Random = Random.Default
) {
    private var failedAttempts = 0
    private var lockedUntilMillis = 0L

    fun generateChallenge(): ParentalChallenge {
        val a = random.nextInt(4, 9)
        val b = random.nextInt(3, 9)
        return ParentalChallenge(
            left = a,
            right = b,
            questionAr = "ما ناتج:  $a × $b  ؟",
            answer = a * b
        )
    }

    fun isLocked(nowMillis: Long): Boolean = nowMillis < lockedUntilMillis

    fun remainingLockSeconds(nowMillis: Long): Int =
        ((lockedUntilMillis - nowMillis) / 1000L).toInt().coerceAtLeast(0)

    fun verify(challenge: ParentalChallenge, userAnswer: Int?, nowMillis: Long): Boolean {
        if (isLocked(nowMillis)) return false
        return if (userAnswer != null && userAnswer == challenge.answer) {
            failedAttempts = 0
            lockedUntilMillis = 0L
            true
        } else {
            failedAttempts++
            if (failedAttempts >= MAX_ATTEMPTS) {
                lockedUntilMillis = nowMillis + COOLDOWN_MS
                failedAttempts = 0
            }
            false
        }
    }

    companion object {
        const val MAX_ATTEMPTS = 3
        const val COOLDOWN_MS = 15_000L
        const val REQUIRED_HOLD_MS = 1_500L
    }
}
