package com.aeriotv.android.core.playback

import androidx.media3.common.Player
import com.aeriotv.android.core.playback.NoFirstFrameStallRule.Step
import org.junit.Assert.assertEquals
import org.junit.Test

class NoFirstFrameStallRuleTest {
    /** The stuck channel of 2026-12-25, after 12 s of waiting. */
    private fun decide(
        state: Int = Player.STATE_BUFFERING,
        playWhenReady: Boolean = true,
        steady: Boolean = true,
        frame: Boolean = false,
        video: Boolean = true,
        surface: Boolean = true,
        switching: Boolean = false,
        stuckMs: Long = 12_000,
        aheadMs: Long = 5_311,
        reloadSpent: Boolean = false,
        rebuilt: Boolean = false,
    ) = NoFirstFrameStallRule.decide(
        state, playWhenReady, steady, frame, video, surface, switching, stuckMs, aheadMs, reloadSpent, rebuilt,
    )

    @Test fun stuckWithoutAPictureReloadsOnce() = assertEquals(Step.RELOAD, decide())

    @Test fun stillStuckAfterTheReloadEndsInTheCard() =
        assertEquals(Step.UNAVAILABLE, decide(reloadSpent = true))

    @Test fun theOtherMeasuredRoundsCountToo() {
        for (ahead in listOf(5_465L, 4_788L, 4_529L)) assertEquals(Step.RELOAD, decide(aheadMs = ahead))
    }

    @Test fun waitsBeforeActing() {
        assertEquals(Step.NONE, decide(stuckMs = 0))
        assertEquals(Step.NONE, decide(stuckMs = 11_999))
        assertEquals(Step.NONE, decide(stuckMs = 11_999, reloadSpent = true))
    }

    @Test fun aLowBufferIsTheNetworksProblem() = assertEquals(Step.NONE, decide(aheadMs = 1_499))

    @Test fun aChannelThatShowedAPictureIsLeftAlone() = assertEquals(Step.NONE, decide(frame = true))

    @Test fun aTuneThatNeverPlayedBelongsToTheColdStartNets() =
        assertEquals(Step.NONE, decide(steady = false))

    /** 2026-12-26: the reload never got back to READY, or a rebuild cleared its mark and it ran again. */
    @Test fun afterARebuildTheNextWaitEndsInTheCard() {
        assertEquals(Step.UNAVAILABLE, decide(steady = false, rebuilt = true))
        assertEquals(Step.UNAVAILABLE, decide(steady = true, reloadSpent = false, rebuilt = true))
        assertEquals(Step.NONE, decide(steady = false, rebuilt = true, stuckMs = 11_999))
        assertEquals(Step.NONE, decide(steady = false, rebuilt = true, frame = true))
        assertEquals(Step.NONE, decide(steady = false, rebuilt = true, aheadMs = 1_499))
    }

    /** 2026-12-26: the player was still BUFFERING after the reload, and "Buffering..." stayed for good. */
    @Test fun aReloadThatNeverPlayedEndsInTheCardToo() {
        assertEquals(Step.UNAVAILABLE, decide(steady = false, reloadSpent = true))
        assertEquals(Step.NONE, decide(steady = false, reloadSpent = true, stuckMs = 11_999))
    }

    @Test fun aPlayingOrPausedPlayerIsLeftAlone() {
        assertEquals(Step.NONE, decide(state = Player.STATE_READY))
        assertEquals(Step.NONE, decide(playWhenReady = false))
    }

    @Test fun noPictureIsExpectedWithoutVideoOrSurface() {
        assertEquals(Step.NONE, decide(video = false))
        assertEquals(Step.NONE, decide(surface = false))
    }

    @Test fun aRunningStreamSwitchIsLeftAlone() {
        assertEquals(Step.NONE, decide(switching = true))
        assertEquals(Step.NONE, decide(switching = true, reloadSpent = true))
    }
}
