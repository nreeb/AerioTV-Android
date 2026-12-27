package com.aeriotv.android.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The numbers are from the emulator runs of 2026-12-27: cut off at 0, connected again after 4 s. */
class CutOffReconnectTest {
    private val cutOff = CutOffReconnect()
    private val m3u = "http://host.example/live/2.ts"
    private val dispatcharr = "http://host.example/proxy/ts/stream/0000"

    /** The second after the cut at which the connection is given up, when the watchdog looks once a second. */
    private fun givenUpAt(
        url: String = m3u,
        prime: Long = 4_000,
        bytes: Long = 0,
        waiting: Boolean = true,
        canWalk: Boolean = false,
    ) = (4L..53L).firstOrNull {
        cutOff.isDue(prime, it * 1_000, bytes, CutOffReconnect.waitMs(url, 1_751), waiting, canWalk)
    }

    @Test fun silentConnectionAfterACutOffIsGivenUpEarly() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(32L, givenUpAt())
    }

    @Test fun dispatcharrGetsTheTimeItNeedsToChangeSource() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(46L, givenUpAt(dispatcharr))
    }

    @Test fun aSlowChannelGetsMoreTimeButNeverTheWholeWait() {
        assertEquals(28_000L, CutOffReconnect.waitMs(m3u, null))
        assertEquals(36_000L, CutOffReconnect.waitMs(m3u, 24_000))
        assertEquals(45_000L, CutOffReconnect.waitMs(m3u, 40_000))
        assertEquals(42_000L, CutOffReconnect.waitMs(dispatcharr, null))
        assertEquals(45_000L, CutOffReconnect.waitMs(dispatcharr, 40_000))
        assertTrue(CutOffReconnect.waitMs(dispatcharr, Int.MAX_VALUE / 4) < 50_000L)
    }

    @Test fun aChannelThatIsOnlyStartingKeepsTheFullWait() {
        assertNull(givenUpAt())
        cutOff.onReconnect(4_000, hadPlayed = false)
        assertNull(givenUpAt())
    }

    @Test fun anyByteMeansTheServerIsThere() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertNull(givenUpAt(bytes = 188))
    }

    @Test fun aPausedPlayerAndATuneThatCanWalkAreLeftAlone() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertNull(givenUpAt(waiting = false))
        assertNull(givenUpAt(canWalk = true))
    }

    @Test fun onlyOnceForEachCutOff() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        cutOff.onReconnect(5_000, hadPlayed = false)
        assertNull(givenUpAt(prime = 5_000))
        cutOff.onReconnect(6_000, hadPlayed = true)
        assertEquals(34L, givenUpAt(prime = 6_000))
    }

    @Test fun aLaterTuneIsATuneOfItsOwn() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertNull(givenUpAt(prime = 5_000))
    }
}
