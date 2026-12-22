package com.aeriotv.android.core.playback

import com.aeriotv.android.core.playback.Live503WalkGate.Next
import com.aeriotv.android.core.playback.LiveStreamFailover.WalkOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Live503WalkGateTest {

    private val url = "http://server/proxy/ts/stream/abc"
    private val other = "http://server/proxy/ts/stream/xyz"

    @Test fun nothingPendingMeansTheGenericLadderRuns() {
        val gate = Live503WalkGate()
        assertFalse(gate.isPending(url, 1_000))
    }

    /** The bug: the generic ladder reloaded at once and its second failure
     *  cancelled the walk. While the step is pending it must stand down. */
    @Test fun genericLadderStandsDownWhileTheWalkStepIsPending() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        assertTrue(gate.isPending(url, 1_015))
        assertTrue(gate.isPending(url, 1_000 + Live503WalkGate.WALK_TIMEOUT_MS - 1))
    }

    @Test fun switchedReopensTheSameUrl() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.REPRIME_SAME_URL, gate.onOutcome(WalkOutcome.SWITCHED, url))
        assertFalse(gate.isPending(url, 1_500))
    }

    /** Nothing to switch to, and the player error already stood down: the
     *  gate has to run the ladder or nothing ever would. */
    @Test fun noSwitchAfterTheErrorStoodDownRunsTheGenericLadder() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.GENERIC_LADDER, gate.onOutcome(WalkOutcome.NO_SWITCH, url))
        assertFalse(gate.isPending(url, 1_100))
    }

    /** The walk answered before the terminal error arrived (no hooks, session
     *  gone): the error finds nothing pending and runs the ladder itself, so
     *  the gate must not run it a second time. */
    @Test fun noSwitchBeforeTheErrorLeavesTheLadderToTheError() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.NO_SWITCH, url))
        assertFalse(gate.isPending(url, 1_010))
    }

    /** A 503 in the middle of playback: the step ends at once ("bytes
     *  arrived") and must not leave the viewer waiting out the time bound. */
    @Test fun abortedAfterTheErrorStoodDownRunsTheGenericLadderAtOnce() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.GENERIC_LADDER, gate.onOutcome(WalkOutcome.ABORTED, url))
        assertFalse(gate.isPending(url, 1_001))
        // Nothing left for the time bound to do.
        assertEquals(Next.NOTHING, gate.onTimeout(url))
    }

    /** The step aborted inside the 503 call, before the terminal error: the
     *  error finds nothing pending and runs the ladder itself, once. */
    @Test fun abortedBeforeTheErrorLeavesTheLadderToTheError() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.ABORTED, url))
        assertFalse(gate.isPending(url, 1_000))
    }

    @Test fun abortedForAnotherUrlDoesNothing() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.ABORTED, other))
    }

    /** Exhausted raises the unavailable card through the walk's own hook. */
    @Test fun exhaustedLeavesTheCardToTheWalk() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.EXHAUSTED, url))
        assertFalse(gate.isPending(url, 1_100))
    }

    /** A walk that never reports is bounded: the ladder runs after all. */
    @Test fun timeoutRunsTheGenericLadder() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertFalse(gate.isPending(url, 1_000 + Live503WalkGate.WALK_TIMEOUT_MS))
        assertEquals(Next.GENERIC_LADDER, gate.onTimeout(url))
        assertEquals(Next.NOTHING, gate.onTimeout(url))
    }

    @Test fun aSecond503ForTheSameUrlDoesNotExtendTheBound() {
        val gate = Live503WalkGate(timeoutMs = 10_000)
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        gate.begin(url, 9_000)
        assertFalse(gate.isPending(url, 11_000))
        // The stand-down is remembered across the repeat.
        assertEquals(Next.GENERIC_LADDER, gate.onOutcome(WalkOutcome.NO_SWITCH, url))
    }

    /** Channel change during the step: the outcome and the timeout belong
     *  to a stream nobody is watching. */
    @Test fun outcomeForAnotherUrlDoesNothing() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        assertFalse(gate.isPending(other, 1_100))
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.SWITCHED, other))
        gate.begin(url, 2_000)
        gate.noteErrorStoodDown()
        assertEquals(Next.NOTHING, gate.onTimeout(other))
        gate.begin(url, 3_000)
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.SWITCHED, null))
    }

    @Test fun clearForgetsTheWalk() {
        val gate = Live503WalkGate()
        gate.begin(url, 1_000)
        gate.noteErrorStoodDown()
        gate.clear()
        assertFalse(gate.isPending(url, 1_100))
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.NO_SWITCH, url))
        assertEquals(Next.NOTHING, gate.onTimeout(url))
    }

    @Test fun anOutcomeWithNothingPendingDoesNothing() {
        val gate = Live503WalkGate()
        gate.noteErrorStoodDown()
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.SWITCHED, url))
        assertEquals(Next.NOTHING, gate.onOutcome(WalkOutcome.NO_SWITCH, url))
    }
}
