package com.aeriotv.android.core.playback.blackout

import com.aeriotv.android.core.playback.blackout.PinnedFeedWatch.Action
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinnedFeedWatchTest {
    private val watch = PinnedFeedWatch()

    /** One look a second from [from] to [to]; what it asked for, by second. */
    private fun run(from: Int, to: Int, playing: Boolean = false, failed: Boolean = false) =
        (from..to).associateWith { watch.observe(playing, failed, it * 1_000L) }.filterValues { it != Action.NONE }

    @Test fun aPlayingFeedIsLeftAlone() = assertEquals(emptyMap<Int, Action>(), run(0, 600, playing = true))

    @Test fun aShortStallIsLeftAlone() {
        // 14.8 seconds, the longest single silence in the log of 2026-12-31.
        assertEquals(emptyMap<Int, Action>(), run(0, 15))
        assertEquals(emptyMap<Int, Action>(), run(16, 20, playing = true))
        assertEquals(emptyMap<Int, Action>(), run(21, 36))
    }

    @Test fun aLongStallLooksAtTheOthersAndThenGivesUp() =
        assertEquals(mapOf(20 to Action.TRY_OTHERS, 60 to Action.BACK_TO_CHANNEL), run(0, 60))

    @Test fun theMinuteStartsAgainAfterALook() {
        run(0, 20)
        watch.restart()
        assertEquals(mapOf(130 to Action.BACK_TO_CHANNEL), run(70, 130))
    }

    @Test fun withTheScreenOffItOnlyGoesBack() {
        val asked = (0..60).associateWith { watch.observe(false, true, it * 1_000L, canLook = false) }
        assertEquals(mapOf(60 to Action.BACK_TO_CHANNEL), asked.filterValues { it != Action.NONE })
    }

    @Test fun aStoppedPictureIsKnownAsOne() {
        run(0, 2)
        assertFalse(watch.standsStill(2_000L))
        run(3, 3)
        assertTrue(watch.standsStill(3_000L))
        run(4, 4, playing = true)
        assertFalse(watch.standsStill(60_000L))
    }

    @Test fun aFailedFeedLooksAtOnce() =
        assertEquals(mapOf(0 to Action.TRY_OTHERS), run(0, 59, failed = true))

    @Test fun aFeedThatComesBackInTimeIsKept() {
        // Gone with an error and back 50 seconds later, twice that evening.
        run(0, 50, failed = true)
        assertEquals(emptyMap<Int, Action>(), run(51, 120, playing = true))
    }

    @Test fun aShakyFeedIsNotLeftEveryMinute() {
        assertEquals(mapOf(20 to Action.TRY_OTHERS), run(0, 25))
        run(26, 60, playing = true)
        assertEquals(emptyMap<Int, Action>(), run(61, 90))
        run(91, 400, playing = true)
        assertEquals(mapOf(421 to Action.TRY_OTHERS), run(401, 425))
    }
}
