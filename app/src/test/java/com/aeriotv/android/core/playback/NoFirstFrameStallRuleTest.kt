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

    /** 2026-12-26, in ms after 16:19:00: BUFFERING at 56526, reload at 68631, and the card had come at 69704. */
    @Test fun aReloadStartsTheWaitAgain() {
        fun waited(now: Long) = NoFirstFrameStallRule.stuckMs(now, bufferingSinceMs = 56_526, surfaceSinceMs = 40_000, openedAtMs = 68_631)
        assertEquals(1_073, waited(69_704))
        assertEquals(Step.NONE, decide(steady = false, reloadSpent = true, stuckMs = waited(69_704)))
        assertEquals(Step.UNAVAILABLE, decide(steady = false, reloadSpent = true, stuckMs = waited(80_631)))
    }

    /** A server that needs 25 s to send anything after the reload gets its 12 s from the first media on. */
    @Test fun aSlowServerIsNotCutOffWhenItsFirstMediaArrives() {
        var since = 0L
        fun tick(now: Long, aheadMs: Long, state: Int = Player.STATE_BUFFERING, play: Boolean = true): Long {
            since = NoFirstFrameStallRule.waitingSinceMs(since, now, state, play, aheadMs)
            return NoFirstFrameStallRule.stuckMs(now, since, surfaceSinceMs = 1, openedAtMs = 1_000)
        }
        assertEquals(0, tick(1_000, aheadMs = 0))
        assertEquals(0, tick(20_000, aheadMs = 0))
        assertEquals(0, tick(26_000, aheadMs = 1_500))
        assertEquals(Step.NONE, decide(steady = false, reloadSpent = true, stuckMs = tick(37_999, 9_000), aheadMs = 9_000))
        assertEquals(Step.UNAVAILABLE, decide(steady = false, reloadSpent = true, stuckMs = tick(38_000, 9_000), aheadMs = 9_000))
        // A pause, playing, or running dry starts it again.
        assertEquals(0, tick(39_000, 9_000, play = false))
        assertEquals(0, tick(40_000, 9_000))
        assertEquals(0, tick(41_000, 9_000, state = Player.STATE_READY))
        assertEquals(0, tick(42_000, 9_000))
        assertEquals(0, tick(43_000, 1_499))
    }

    @Test fun theWaitCountsFromTheLastThingThatHappened() {
        assertEquals(0, NoFirstFrameStallRule.stuckMs(90_000, bufferingSinceMs = 0, surfaceSinceMs = 1, openedAtMs = 1))
        assertEquals(20_000, NoFirstFrameStallRule.stuckMs(90_000, bufferingSinceMs = 70_000, surfaceSinceMs = 1, openedAtMs = 60_000))
        assertEquals(5_000, NoFirstFrameStallRule.stuckMs(90_000, bufferingSinceMs = 70_000, surfaceSinceMs = 85_000, openedAtMs = 60_000))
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
