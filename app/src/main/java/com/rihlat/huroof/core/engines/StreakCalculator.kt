package com.rihlat.huroof.core.engines

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Computes the child's daily streak with a gentle grace rule:
 * - Same day: keep current streak.
 * - Yesterday (diff = 1 day): increment streak by 1.
 * - 2 days gap (gentle grace freeze): keep current streak without punishing the child!
 * - 3+ days gap: restart softly at 1.
 */
object StreakCalculator {

    fun nextStreak(
        lastPlayedDateKey: String,
        todayDateKey: String,
        currentStreak: Int
    ): Int {
        val safeCurrent = currentStreak.coerceAtLeast(1)
        if (lastPlayedDateKey.isBlank()) return 1
        if (lastPlayedDateKey == todayDateKey) return safeCurrent

        val daysDiff = diffDays(lastPlayedDateKey, todayDateKey) ?: return 1
        return when {
            daysDiff <= 0 -> safeCurrent
            daysDiff == 1 -> safeCurrent + 1
            daysDiff == 2 -> safeCurrent // Kind grace freeze day!
            else -> 1
        }
    }

    private fun diffDays(fromKey: String, toKey: String): Int? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val from: Date = sdf.parse(fromKey) ?: return null
            val to: Date = sdf.parse(toKey) ?: return null
            TimeUnit.MILLISECONDS.toDays(to.time - from.time).toInt()
        } catch (_: Exception) {
            null
        }
    }
}
