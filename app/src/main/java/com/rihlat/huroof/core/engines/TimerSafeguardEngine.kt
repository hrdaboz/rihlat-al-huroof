package com.rihlat.huroof.core.engines

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScreenTimeStatus(
    val secondsPlayedToday: Int,
    val limitSeconds: Int, // 0 = unlimited
    val remainingSeconds: Int,
    val isWarningPhase: Boolean, // last 3 minutes
    val isLimitReached: Boolean
)

/**
 * Dual timer safeguard:
 * 1. Parental daily screen-time limit (with 3-minute gentle wind-down warning & bonus support).
 * 2. Idle detection threshold (pauses counter after 60s of inactivity).
 */
object TimerSafeguardEngine {

    const val IDLE_TIMEOUT_MS = 60_000L
    const val WARNING_WINDOW_SECONDS = 180
    const val SOFT_GAME_TIMER_SECONDS = 60

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun evaluate(
        secondsPlayedToday: Int,
        dailyLimitMinutes: Int,
        bonusMinutesGranted: Int = 0
    ): ScreenTimeStatus {
        if (dailyLimitMinutes <= 0) {
            return ScreenTimeStatus(
                secondsPlayedToday = secondsPlayedToday,
                limitSeconds = 0,
                remainingSeconds = Int.MAX_VALUE,
                isWarningPhase = false,
                isLimitReached = false
            )
        }
        val limitSeconds = (dailyLimitMinutes + bonusMinutesGranted) * 60
        val remaining = (limitSeconds - secondsPlayedToday).coerceAtLeast(0)
        return ScreenTimeStatus(
            secondsPlayedToday = secondsPlayedToday,
            limitSeconds = limitSeconds,
            remainingSeconds = remaining,
            isWarningPhase = remaining in 1..WARNING_WINDOW_SECONDS,
            isLimitReached = remaining == 0
        )
    }

    fun formatMinutesSeconds(totalSeconds: Int): String {
        val s = totalSeconds.coerceAtLeast(0)
        val m = s / 60
        val r = s % 60
        return "%02d:%02d".format(Locale.US, m, r)
    }
}
