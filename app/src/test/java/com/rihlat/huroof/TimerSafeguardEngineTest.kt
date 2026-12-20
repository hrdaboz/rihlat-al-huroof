package com.rihlat.huroof

import com.rihlat.huroof.core.engines.TimerSafeguardEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerSafeguardEngineTest {

    @Test
    fun unlimitedModeNeverTriggersLimit() {
        val status = TimerSafeguardEngine.evaluate(secondsPlayedToday = 99999, dailyLimitMinutes = 0)
        assertFalse(status.isLimitReached)
        assertFalse(status.isWarningPhase)
    }

    @Test
    fun detectsWarningPhaseAndLimitAndBonus() {
        val warning = TimerSafeguardEngine.evaluate(secondsPlayedToday = 14 * 60, dailyLimitMinutes = 15)
        assertTrue(warning.isWarningPhase)
        assertFalse(warning.isLimitReached)

        val reached = TimerSafeguardEngine.evaluate(secondsPlayedToday = 15 * 60, dailyLimitMinutes = 15)
        assertTrue(reached.isLimitReached)

        val extended = TimerSafeguardEngine.evaluate(
            secondsPlayedToday = 15 * 60,
            dailyLimitMinutes = 15,
            bonusMinutesGranted = 10
        )
        assertFalse(extended.isLimitReached)
        assertEquals(600, extended.remainingSeconds)
    }
}
