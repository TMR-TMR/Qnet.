package io.github.tmrtmr.qnet.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TokenRateMeterTest {
    @Test
    fun `starts measuring after the first token so model load time is excluded`() {
        var now = 1_000_000_000L
        val meter = TokenRateMeter(clockNanos = { now })
        meter.start()
        now += 60_000_000_000L
        assertNull(meter.recordToken())
        now += 2_000_000_000L
        assertEquals(0.5, meter.recordToken()!!, 0.0001)
    }

    @Test
    fun `does not report a rate before timing has started`() {
        val meter = TokenRateMeter(clockNanos = { 1_000_000_000L })
        assertNull(meter.recordToken())
    }
}
