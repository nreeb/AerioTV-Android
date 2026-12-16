package com.aeriotv.android.core.playback

import com.aeriotv.android.core.playback.LiveCushionPolicy.Action
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveCushionPolicyTest {

    private fun decide(
        slowing: Boolean = false,
        slowedFor: Long = 0,
        low: Long = 5_000,
        gap: Long = 9_000,
        ratio: Double? = 1.0,
        target: Long = 12_000,
        now: Long = 100_000,
        coolOff: Long = 0,
    ) = LiveCushionPolicy.decide(slowing, slowedFor, low, gap, ratio, target, now, coolOff)

    /** One sample a second; media jumps +10 s every 10 s (real time on average). */
    private fun burstySamples(untilSec: Int): List<Pair<Long, Long>> =
        (0..untilSec).map { t -> t * 1_000L to (t / 10) * 10_000L }

    @Test fun burstyFeedKeepsUpOverTheLongWindowEvenWithATrailingGap() {
        // Last burst at t=100, then 9 s of silence: the stall moment.
        val ratio = LiveCushionPolicy.longRatio(burstySamples(109))
        assertNotNull(ratio)
        assertEquals(1.0, ratio!!, 0.02)
    }

    @Test fun theThirtySecondWindowMisreadsTheSameFeed() {
        // What the old check saw: roughly the trailing 30 s, starting between bursts.
        val s = burstySamples(109).filter { it.first >= 81_000L }
        val short = (s.last().second - s.first().second).toDouble() / (s.last().first - s.first().first)
        assertTrue("short ratio $short should read below 0.9", short < 0.9)
    }

    @Test fun starvedFeedStaysLowInTheLongWindow() {
        val s = (0..100).map { t -> t * 1_000L to (t * 700L) }
        assertEquals(0.7, LiveCushionPolicy.longRatio(s)!!, 0.02)
    }

    @Test fun longRatioNeedsASpanAndAnAdvance() {
        assertNull(LiveCushionPolicy.longRatio(emptyList()))
        assertNull(LiveCushionPolicy.longRatio(burstySamples(30)))
        assertNull(LiveCushionPolicy.longRatio((0..60).map { it * 1_000L to 5_000L }))
    }

    @Test fun effectiveRatioCountsAFeedAsKeepingUpWhenEitherWindowSaysSo() {
        assertEquals(1.0, LiveCushionPolicy.effectiveRatio(0.7, 1.0)!!, 0.0)
        assertEquals(0.7, LiveCushionPolicy.effectiveRatio(0.7, 0.68)!!, 0.0)
        assertEquals(0.76, LiveCushionPolicy.effectiveRatio(0.76, null)!!, 0.0)
        assertEquals(0.95, LiveCushionPolicy.effectiveRatio(null, 0.95)!!, 0.0)
        assertNull(LiveCushionPolicy.effectiveRatio(null, null))
    }

    @Test fun targetCoversTheGapWithMarginAndRespectsTheCaps() {
        assertEquals(12_000L, LiveCushionPolicy.cushionTargetMs(9_700, 12_000, 20_000))
        assertEquals(8_000L, LiveCushionPolicy.cushionTargetMs(4_000, 12_000, 20_000))
        assertEquals(8_500L, LiveCushionPolicy.cushionTargetMs(9_700, 12_000, 8_500))
    }

    @Test fun startsOnlyWhenTheGapOutgrowsTheLowWaterMarkOnAFeedThatKeepsUp() {
        assertEquals(Action.START, decide())
        assertEquals(Action.NONE, decide(low = 12_000))
        assertEquals(Action.NONE, decide(gap = 2_000))
        assertEquals(Action.NONE, decide(ratio = null))
        assertEquals(Action.NONE, decide(ratio = 0.8))
    }

    @Test fun coolOffBlocksARestart() {
        assertEquals(Action.NONE, decide(now = 100_000, coolOff = 200_000))
        assertEquals(Action.START, decide(now = 200_000, coolOff = 200_000))
    }

    @Test fun stopsOnceTheLowWaterMarkCoversTheGapButNotBeforeTheMinimumDwell() {
        assertEquals(Action.NONE, decide(slowing = true, slowedFor = 5_000, low = 13_000))
        assertEquals(Action.STOP, decide(slowing = true, slowedFor = 10_000, low = 13_000))
        assertEquals(Action.NONE, decide(slowing = true, slowedFor = 60_000, low = 6_000))
    }

    @Test fun stopsWhenTheFeedFallsBehindRealTimeOrTheSlowdownRunsTooLong() {
        assertEquals(Action.STOP, decide(slowing = true, slowedFor = 20_000, low = 5_000, ratio = 0.8))
        assertEquals(
            Action.STOP,
            decide(slowing = true, slowedFor = LiveCushionPolicy.MAX_SLOW_MS, low = 5_000),
        )
    }
}
