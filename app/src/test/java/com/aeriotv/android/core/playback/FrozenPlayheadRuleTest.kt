package com.aeriotv.android.core.playback

import androidx.media3.common.Player
import com.aeriotv.android.core.playback.FrozenPlayheadRule.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FrozenPlayheadRuleTest {

    private fun decide(
        now: Long,
        state: Int = Player.STATE_READY,
        playWhenReady: Boolean = true,
        suppressed: Boolean = false,
        advanced: Boolean = false,
        lastAdvanceAt: Long = 0,
        runningSince: Long = 1_000,
        bufferAhead: Long = 8_000,
        healsSpent: Int = 0,
    ) = FrozenPlayheadRule.decide(
        nowMs = now,
        playbackState = state,
        playWhenReady = playWhenReady,
        suppressed = suppressed,
        playheadAdvanced = advanced,
        lastAdvanceAtMs = lastAdvanceAt,
        runningSinceMs = runningSince,
        bufferAheadMs = bufferAhead,
        healsSpent = healsSpent,
    )

    /** The wedge: READY, playWhenReady, a full buffer, a playhead that last
     *  moved 12 s ago. The stale reload never fires here (buffer not empty). */
    @Test fun frozenWithAFullBufferReprimesAfterTheThreshold() {
        assertEquals(Step.NONE, decide(now = 60_000 + 11_999, lastAdvanceAt = 60_000))
        assertEquals(Step.REPRIME, decide(now = 60_000 + 12_000, lastAdvanceAt = 60_000))
    }

    @Test fun stillFrozenAfterTheReprimeRebuilds() {
        assertEquals(Step.REBUILD, decide(now = 72_000, lastAdvanceAt = 60_000, healsSpent = 1))
        assertEquals(Step.REBUILD, decide(now = 72_000, lastAdvanceAt = 60_000, healsSpent = 2))
    }

    /** The clock starts when playback was told to run, not at the tune: a
     *  player that just reached READY after a long start gate is not frozen. */
    @Test fun aFreshReadyIsNotFrozen() {
        assertEquals(Step.NONE, decide(now = 30_500, lastAdvanceAt = 10_000, runningSince = 30_000))
        assertEquals(Step.NONE, decide(now = 41_999, lastAdvanceAt = 10_000, runningSince = 30_000))
        assertEquals(Step.REPRIME, decide(now = 42_000, lastAdvanceAt = 10_000, runningSince = 30_000))
    }

    @Test fun aMovingPlayheadIsNeverHealed() {
        assertEquals(Step.NONE, decide(now = 99_000, advanced = true, lastAdvanceAt = 60_000))
    }

    /** An underrun or the start gate: the existing rules own BUFFERING. */
    @Test fun bufferingIsLeftToTheExistingRules() {
        assertEquals(Step.NONE, decide(now = 99_000, state = Player.STATE_BUFFERING, lastAdvanceAt = 60_000))
        assertEquals(Step.NONE, decide(now = 99_000, state = Player.STATE_IDLE, lastAdvanceAt = 60_000))
        assertEquals(Step.NONE, decide(now = 99_000, state = Player.STATE_ENDED, lastAdvanceAt = 60_000))
    }

    /** Pause, a resume gate and an audio-only hold all drop playWhenReady. */
    @Test fun aPausedOrHeldPlayerIsNotFrozen() {
        assertEquals(Step.NONE, decide(now = 99_000, playWhenReady = false, lastAdvanceAt = 60_000))
        // Not running at all: the running stamp is cleared.
        assertEquals(Step.NONE, decide(now = 99_000, lastAdvanceAt = 60_000, runningSince = 0))
    }

    /** A phone call takes audio focus: READY, playWhenReady true, playhead
     *  frozen for as long as the call lasts, and nothing is wrong. */
    @Test fun suppressedPlaybackIsNotFrozen() {
        assertEquals(Step.NONE, decide(now = 600_000, suppressed = true, lastAdvanceAt = 60_000))
    }

    /** Under 1.5 s buffered the freeze may be the network's: the starving
     *  and stale-reload rules own it, as before. */
    @Test fun aNearlyEmptyBufferIsLeftToTheNetworkRules() {
        assertEquals(Step.NONE, decide(now = 99_000, lastAdvanceAt = 60_000, bufferAhead = 1_499))
        assertEquals(Step.NONE, decide(now = 99_000, lastAdvanceAt = 60_000, bufferAhead = 0))
        assertEquals(Step.REPRIME, decide(now = 99_000, lastAdvanceAt = 60_000, bufferAhead = 1_500))
    }

    /** The ladder starts over only once the playhead has been moving well
     *  after the last heal. */
    @Test fun healedNeedsAMovingPlayheadWellAfterTheHeal() {
        val heal = 100_000L
        assertFalse(FrozenPlayheadRule.healed(true, true, heal + 29_999, heal))
        assertTrue(FrozenPlayheadRule.healed(true, true, heal + 30_000, heal))
        // Frozen, or not running: no.
        assertFalse(FrozenPlayheadRule.healed(false, true, heal + 60_000, heal))
        assertFalse(FrozenPlayheadRule.healed(true, false, heal + 60_000, heal))
    }

    /** A re-primed stream that plays for a moment and wedges again must not
     *  reset the ladder: the next step is the rebuild, not another re-prime. */
    @Test fun aBriefMoveRightAfterTheReprimeDoesNotResetTheLadder() {
        val heal = 100_000L
        // Position jumps when the re-primed stream starts, 9 s after the heal.
        assertFalse(FrozenPlayheadRule.healed(true, true, heal + 9_000, heal))
        // It wedges again; 12 s later the rule escalates.
        assertEquals(
            Step.REBUILD,
            decide(now = heal + 21_200, lastAdvanceAt = heal + 9_200, runningSince = heal + 9_000, healsSpent = 1),
        )
    }

    @Test fun constantsAreTheDocumentedOnes() {
        assertEquals(12_000L, FrozenPlayheadRule.FROZEN_HEAL_MS)
        assertEquals(AerioExoPlayerHolder.STALL_BUFFER_AHEAD_MS, FrozenPlayheadRule.MIN_BUFFER_AHEAD_MS)
    }
}
