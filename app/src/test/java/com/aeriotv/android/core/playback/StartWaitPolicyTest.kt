package com.aeriotv.android.core.playback

import com.aeriotv.android.core.preferences.LearnedStartBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StartWaitPolicyTest {
    private val hour = 60L * 60L * 1_000L
    private val day = StartWaitPolicy.TRY_AGAIN_MS
    private var entry: LearnedStartBuffer? = null

    private fun stall(at: Long, gap: Long = 7_000, counted: Boolean = false) {
        StartWaitPolicy.afterStall(entry, gap, counted, at, maxMs = 10_000)?.let { entry = it }
    }
    private fun goodPlay(at: Long) { StartWaitPolicy.afterGoodPlay(entry, at)?.let { entry = it } }
    private fun wait(at: Long) = StartWaitPolicy.waitMs(entry, at)

    @Test
    fun `the third slow play in a row makes it wait`() {
        stall(at = 0); assertEquals(0, wait(1))
        stall(at = hour); assertEquals(0, wait(hour))
        stall(at = 2 * hour); assertEquals(8_000, wait(2 * hour))
    }

    @Test
    fun `many stalls in one play count once`() {
        stall(at = 0)
        repeat(9) { stall(at = it * 1_000L, counted = true) }
        assertEquals(1, entry?.slowPlays)
        assertEquals(0, wait(10_000))
    }

    @Test
    fun `a good play in between starts the count over`() {
        stall(at = 0); stall(at = hour); goodPlay(2 * hour)
        stall(at = 3 * hour); stall(at = 4 * hour)
        assertEquals(0, wait(4 * hour))
    }

    @Test
    fun `a stall without a real silence is not the channel's doing`() {
        repeat(5) { stall(at = it * hour, gap = 30) }
        assertNull(entry)
    }

    @Test
    fun `after a day it starts at once again, however often it was opened or stalled`() {
        repeat(3) { stall(at = it * hour) }
        val on = 2 * hour
        stall(at = on + 12 * hour, gap = 9_000)
        assertEquals(10_000, wait(on + day))
        assertEquals(0, wait(on + day + 1))
    }

    @Test
    fun `a daily retry that stalls brings the wait back, as long as it has to be now`() {
        repeat(3) { stall(at = it * hour, gap = 9_000) }
        val retry = 2 * hour + day + 1
        stall(at = retry, gap = 3_000)
        assertEquals(4_000, wait(retry))
        assertEquals(0, wait(retry + day + 1))
    }

    @Test
    fun `a daily retry that goes well forgives the channel`() {
        repeat(3) { stall(at = it * hour) }
        val retry = 2 * hour + day + 1
        goodPlay(retry); stall(at = retry + hour)
        assertEquals(0, wait(retry + hour))
        assertEquals(1, entry?.slowPlays)
    }

    @Test
    fun `a good play that had waited changes nothing`() {
        repeat(3) { stall(at = it * hour) }
        goodPlay(3 * hour)
        assertEquals(8_000, wait(3 * hour))
    }

    @Test
    fun `what earlier versions stored starts at once`() {
        entry = LearnedStartBuffer(ms = 10_000, learnedAtMs = 0)
        assertEquals(0, wait(1))
        stall(at = hour, gap = 2_000)
        assertEquals(LearnedStartBuffer(3_000, hour, slowPlays = 1), entry)
    }
}
