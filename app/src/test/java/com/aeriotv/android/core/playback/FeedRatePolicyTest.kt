package com.aeriotv.android.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedRatePolicyTest {

    /** One sample a second; media jumps +10 s every 10 s (real time on average). */
    private fun burstySamples(untilSec: Int): List<Pair<Long, Long>> =
        (0..untilSec).map { t -> t * 1_000L to (t / 10) * 10_000L }

    @Test fun burstyFeedKeepsUpOverTheLongWindowEvenWithATrailingGap() {
        // Last burst at t=100, then 9 s of silence: the stall moment.
        val ratio = FeedRatePolicy.longRatio(burstySamples(109))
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
        assertEquals(0.7, FeedRatePolicy.longRatio(s)!!, 0.02)
    }

    @Test fun longRatioNeedsASpanAndAnAdvance() {
        assertNull(FeedRatePolicy.longRatio(emptyList()))
        assertNull(FeedRatePolicy.longRatio(burstySamples(30)))
        assertNull(FeedRatePolicy.longRatio((0..60).map { it * 1_000L to 5_000L }))
    }

    @Test fun effectiveRatioCountsAFeedAsKeepingUpWhenEitherWindowSaysSo() {
        assertEquals(1.0, FeedRatePolicy.effectiveRatio(0.7, 1.0, 9_000)!!, 0.0)
        assertEquals(0.7, FeedRatePolicy.effectiveRatio(0.7, 0.68, 9_000)!!, 0.0)
        assertEquals(0.76, FeedRatePolicy.effectiveRatio(0.76, null, 9_000)!!, 0.0)
        assertEquals(0.95, FeedRatePolicy.effectiveRatio(null, 0.95, 9_000)!!, 0.0)
        assertNull(FeedRatePolicy.effectiveRatio(null, null, 0))
    }

    @Test fun aFeedThatWentQuietForGoodIsNotMistakenForABurstyOne() {
        // 21:38 to 21:40 on the Chromecast: no bytes for 88 s, long ratio still read 1.02.
        assertEquals(0.0, FeedRatePolicy.effectiveRatio(0.0, 1.02, 88_000)!!, 0.0)
        assertEquals(0.1, FeedRatePolicy.effectiveRatio(0.1, 1.02, 16_000)!!, 0.0)
        // A 10 s burst gap is still a bursty feed.
        assertEquals(1.02, FeedRatePolicy.effectiveRatio(0.7, 1.02, 10_000)!!, 0.0)
        assertEquals(1.02, FeedRatePolicy.effectiveRatio(0.7, 1.02, FeedRatePolicy.MAX_SILENCE_FOR_LONG_MS)!!, 0.0)
    }
}
