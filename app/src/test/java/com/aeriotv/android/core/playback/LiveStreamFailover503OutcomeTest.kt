package com.aeriotv.android.core.playback

import com.aeriotv.android.core.playback.LiveStreamFailover.WalkOutcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every way a walk step that began on a 503 can end is reported, so the live
 * holder's [Live503WalkGate] never waits its whole time bound for an answer
 * that will not come. The case that started this: a 503 in the middle of
 * playback, where bytes had already arrived and the step ended without a
 * word.
 */
class LiveStreamFailover503OutcomeTest {

    private val channel = "playlist:11111111-2222-3333-4444-555555555555"

    private class Rig {
        val scope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        val failover = LiveStreamFailover(scope)
        val outcomes = mutableListOf<Pair<Boolean, WalkOutcome>>()
        val switchedTo = mutableListOf<Int>()

        init {
            failover.hooks = LiveStreamFailover.Hooks(
                canSwitch = { true },
                listStreamIds = { listOf(1, 2, 3) },
                currentStreamId = { 1 },
                changeStream = { _, streamId -> switchedTo += streamId },
            )
            failover.onWalkOutcome = { from503, outcome -> outcomes += from503 to outcome }
        }

        fun close() {
            failover.resetWalk()
            scope.cancel()
        }
    }

    /** Mid-play 503: the tune already delivered bytes, so the step must not
     *  switch, and must say so at once. */
    @Test fun stepEndedWithoutSwitchingAfterBytesReportsAborted() {
        val rig = Rig()
        try {
            rig.failover.onLiveTune(channel, "News", userInitiated = true)
            rig.failover.noteFirstByte()
            rig.failover.onServer503("No available streams for this channel")
            assertEquals(listOf(true to WalkOutcome.ABORTED), rig.outcomes)
            assertTrue("no change_stream in the middle of playback", rig.switchedTo.isEmpty())
        } finally {
            rig.close()
        }
    }

    /** The 503 answered the tune itself (no byte yet): the walk switches and
     *  reports it, as before. */
    @Test fun a503BeforeAnyByteStillSwitches() {
        val rig = Rig()
        try {
            rig.failover.onLiveTune(channel, "News", userInitiated = true)
            rig.failover.onServer503("No available streams for this channel")
            assertEquals(listOf(2), rig.switchedTo)
            assertEquals(listOf(true to WalkOutcome.SWITCHED), rig.outcomes)
        } finally {
            rig.close()
        }
    }

    /** No live tune is armed (the pipeline was stopped): still an answer. */
    @Test fun a503WithNoTuneReportsAborted() {
        val rig = Rig()
        try {
            rig.failover.onServer503("No available streams for this channel")
            assertEquals(listOf(true to WalkOutcome.ABORTED), rig.outcomes)
        } finally {
            rig.close()
        }
    }

    @Test fun bytesEndAStepBeforeAnyOtherReason() {
        assertEquals("bytes arrived", LiveStreamFailover.walkEndReason(firstByteSeen = true, blockReason = null))
        assertEquals("bytes arrived", LiveStreamFailover.walkEndReason(true, "channel session gone"))
        assertEquals("channel session gone", LiveStreamFailover.walkEndReason(false, "channel session gone"))
        assertNull(LiveStreamFailover.walkEndReason(false, null))
    }

    /** Only the 503 entry has an owner waiting; the silent-start entry keeps
     *  its connection and reports nothing on an early exit, as before. */
    @Test fun onlyThe503EntryReportsAnEarlyExit() {
        assertEquals(WalkOutcome.ABORTED, LiveStreamFailover.earlyExitOutcome(from503 = true))
        assertNull(LiveStreamFailover.earlyExitOutcome(from503 = false))
    }

    /** A 503 that meets a running silent-start step is answered now (that
     *  step reports nothing on a switch); one that meets a running 503 step
     *  waits for that step's own outcome. */
    @Test fun a503MeetingARunningStep() {
        assertTrue(LiveStreamFailover.reportsWhen503MeetsRunningStep(runningStepFrom503 = false))
        assertFalse(LiveStreamFailover.reportsWhen503MeetsRunningStep(runningStepFrom503 = true))
    }
}
