package com.aeriotv.android.core.playback.blackout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Real pictures: TSN 3's "not available in your region" slate, grabbed from the live feed
 * on 2026-12-20 about 2 s apart and shrunk to the 96x54 grey frames the app compares.
 * Its background drifts, so it is never quite still. Fork only, never in a branch for a parent.
 */
class BlackoutRealFramesTest {

    private fun load(name: String): LumaFrame {
        val bytes = requireNotNull(javaClass.classLoader?.getResourceAsStream("blackout/$name")) { name }
            .use { it.readBytes() }
        return LumaFrame(PlayerFrameGrabber.LUMA_WIDTH, PlayerFrameGrabber.LUMA_HEIGHT, bytes)
    }

    private val slate = (1..4).map { load("tsn3-region-slate-$it.luma") }
    private val slateEarlier = load("tsn3-region-slate-earlier.luma")
    private val live = load("tsn3-alternate-live.luma")

    @Test fun theSlateDriftsPastTheStrictStillLimit() {
        assertFalse(BlackoutJudge.isStill(slate))
        assertTrue(BlackoutJudge.isNearlyStill(slate))
    }

    @Test fun theSlateMatchesItselfFifteenMinutesLater() {
        assertEquals(FrameVerdict.Blackout(BlackoutReason.SAME_AS_BLACKOUT), BlackoutJudge.judge(slate, slateEarlier))
    }

    @Test fun theSlateIsNotTheLiveFeed() {
        assertTrue(BlackoutJudge.meanAbsDiff(slate.first(), live) > BlackoutJudge.SAME_SLATE_MAX_DIFF)
    }

    @Test fun theAutomaticCheckActsOnTheDriftingSlateAfterAMinute() {
        val w = BlackoutAutoWatch()
        val acted = (1..8).filter { w.observe(slate, it * BlackoutAutoWatch.SAMPLE_INTERVAL_MS) }
        assertEquals(listOf(BlackoutAutoWatch.DRIFTING_LOOKS), acted)
    }
}
