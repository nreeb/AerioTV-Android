package com.aeriotv.android.feature.multiview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TileStallClockTest {
    private val clock = TileStallClock()
    private val flowing = 100_000L

    /** Polls once a second, as the tile does, and returns the first stall with its time. */
    private fun firstStall(
        fromS: Int,
        toS: Int,
        opened: (Int) -> Long = { 1L },
        buffered: (Int) -> Long = { 0L },
        bytes: (Int) -> Long,
    ): Pair<Int, TileStallClock.Stall>? {
        for (s in fromS..toS) {
            clock.onBuffering(s * 1_000L, opened(s), buffered(s), bytes(s))?.let { return s to it }
        }
        return null
    }

    @Test fun aServerThatNeedsTwentySecondsKeepsItsConnection() {
        // The emulator run of 2026-12-27: nothing for 20 s, then a good stream.
        assertNull(firstStall(1, 24, buffered = { if (it < 22) 0L else (it - 21) * 1_000L }) { if (it < 21) 0L else flowing })
    }

    @Test fun aFewPacketsWhileTheServerSearchesAreNotAFeed() {
        assertNull(firstStall(1, 40) { it * 188L })
    }

    @Test fun aServerThatNeverSendsAnythingIsGivenUpAfterFiftySeconds() {
        assertEquals(51 to TileStallClock.Stall(50_000L, nothingCame = true), firstStall(1, 120) { 0L })
    }

    @Test fun aFeedThatFlowsWithoutFillingTheBufferHasFifteenSecondsFromThen() {
        assertEquals(36 to TileStallClock.Stall(15_000L, nothingCame = false), firstStall(1, 120) { if (it < 21) 0L else flowing })
    }

    @Test fun aTileThatPlayedAndStoppedGettingBytesHasFifteenSeconds() {
        // Streamer 2026-10-10: the loader went silent with no error while the tile played.
        assertEquals(16 to TileStallClock.Stall(15_000L, nothingCame = false), firstStall(1, 120) { 50_000_000L })
    }

    @Test fun aGrowingBufferIsProgress() {
        assertNull(firstStall(1, 60, buffered = { it * 600L }) { flowing })
    }

    @Test fun anotherOpeningStartsTheWaitAgain() {
        assertNull(firstStall(1, 10) { flowing })
        // Opened again at 11 s: the bytes count from zero, and so does the wait.
        assertEquals(61 to TileStallClock.Stall(50_000L, nothingCame = true), firstStall(11, 120, opened = { 11_000L }) { 0L })
    }

    @Test fun aSilentChannelDoesNotUseUpTheWaitOfTheNextOne() {
        // Change Channel after 40 s of nothing, to a channel that is silent too.
        assertNull(firstStall(1, 40) { 0L })
        assertEquals(91 to TileStallClock.Stall(50_000L, nothingCame = true), firstStall(41, 200, opened = { 41_000L }) { 0L })
    }

    @Test fun aSlowFeedThatPlayedIsNotASilentStart() {
        // Radio at 32 kbps plays after 4 s, long before 64 KB have come.
        assertNull(firstStall(1, 4) { it * 4_000L })
        clock.onNotBuffering(1L, ready = true)
        assertEquals(21 to TileStallClock.Stall(15_000L, nothingCame = false), firstStall(6, 120) { 20_000L })
    }

    @Test fun aPauseBeforeAnythingCameIsStillASilentStart() {
        assertNull(firstStall(1, 10) { 0L })
        clock.onNotBuffering(1L, ready = false)
        assertEquals(62 to TileStallClock.Stall(50_000L, nothingCame = true), firstStall(12, 120) { 0L })
    }

    @Test fun theConnectionOutlivesTheWait() {
        assertTrue(TileStallClock.READ_TIMEOUT_MS > TileStallClock.SILENT_START_MS)
    }

    @Test fun playingInBetweenClearsTheWait() {
        assertNull(firstStall(1, 14) { flowing })
        clock.onNotBuffering(1L, ready = true)
        assertEquals(35 to TileStallClock.Stall(15_000L, nothingCame = false), firstStall(20, 120) { flowing })
    }

    @Test fun afterAStallTheCountStartsAgain() {
        assertEquals(16, firstStall(1, 120) { flowing }?.first)
        assertEquals(32, firstStall(17, 120) { flowing }?.first)
    }
}
