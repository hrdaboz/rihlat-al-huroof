package com.rihlat.huroof

import com.rihlat.huroof.core.engines.ParentalGateEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentalGateEngineTest {

    @Test
    fun acceptsCorrectAnswerAndLocksAfterThreeFailures() {
        val engine = ParentalGateEngine()
        val challenge = engine.generateChallenge()
        assertTrue(engine.verify(challenge, challenge.answer, nowMillis = 1_000L))

        val ch2 = engine.generateChallenge()
        assertFalse(engine.verify(ch2, ch2.answer + 1, 2_000L))
        assertFalse(engine.verify(ch2, ch2.answer + 2, 3_000L))
        assertFalse(engine.verify(ch2, ch2.answer + 3, 4_000L))
        assertTrue(engine.isLocked(5_000L))
        assertFalse(engine.isLocked(5_000L + ParentalGateEngine.COOLDOWN_MS))
    }
}
