package com.aeriotv.android.core.playback

import com.aeriotv.android.core.playback.AiringCatchup.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A one hour program that began at [start]. */
class AiringCatchupTest {
    private val min = 60_000L
    private val start = 1_000 * min
    private val end = start + 60 * min

    @Test fun offeredWhileItIsOnAndHasBegun() {
        assertFalse("not yet on", AiringCatchup.offered(start, end, start - min))
        assertFalse("just begun", AiringCatchup.offered(start, end, start + min))
        assertTrue(AiringCatchup.offered(start, end, start + 20 * min))
        assertFalse("over, plain catch-up has it", AiringCatchup.offered(start, end, end))
    }

    @Test fun aSeekStopsBeforeTheLiveMoment() {
        assertEquals(19 * min, AiringCatchup.seekLimit(0L, start, end, start + 20 * min))
        assertEquals(0L, AiringCatchup.seekLimit(0L, start, end, start + 10_000))
    }

    @Test fun aProgramThatIsOverSeeksAsBefore() {
        assertEquals(60 * min - 5_000, AiringCatchup.seekLimit(0L, start, end, end))
        assertEquals(60 * min - 5_000, AiringCatchup.seekLimit(0L, start, end, end + 500 * min))
    }

    @Test fun aSkipAtTheLimitGoesNowhere() {
        val now = start + 20 * min
        assertNull("already there", AiringCatchup.seekTarget(19 * min + 40_000, 19 * min + 10_000, start, end, now))
        assertEquals("as far as there is", 19 * min, AiringCatchup.seekTarget(30 * min, 10 * min, start, end, now))
        assertEquals("back works", 18 * min, AiringCatchup.seekTarget(18 * min, 19 * min + 10_000, start, end, now))
        assertEquals("the same place again, as Retry does", 19 * min + 10_000, AiringCatchup.seekTarget(19 * min + 10_000, 19 * min + 10_000, start, end, now))
        assertEquals("over, as before", 60 * min - 5_000, AiringCatchup.seekTarget(61 * min, 60 * min - 1_000, start, end, end))
    }

    @Test fun onlyAProgramSeenWhileOnIsContinued() {
        assertFalse(AiringCatchup.watchedWhileOn("a", end, end + min))
        assertTrue(AiringCatchup.watchedWhileOn("a", end, end - min))
        assertTrue("it ended while watched", AiringCatchup.watchedWhileOn("a", end, end + min))
        assertTrue(AiringCatchup.watchedWhileOn("b", end, end - min))
        assertFalse("another one since", AiringCatchup.watchedWhileOn("a", end, end + min))
    }

    @Test fun aPartThatEndedIsContinuedFromThere() {
        val c = AiringCatchup.Continuation()
        assertEquals(Step.ASK, c.next(20 * min, start, end, start + 40 * min))
        assertEquals(Step.ASK, c.next(39 * min, start, end, end + min))
    }

    @Test fun itWaitsUntilThereIsMore() {
        val c = AiringCatchup.Continuation()
        assertEquals(Step.WAIT, c.next(20 * min, start, end, start + 21 * min))
        assertEquals(Step.ASK, c.next(20 * min, start, end, start + 22 * min))
    }

    @Test fun itAsksOnceAMinuteAndGivesUpOnce() {
        val c = AiringCatchup.Continuation()
        val steps = (0L..600L).map { it to c.next(20 * min, start, end, start + 40 * min + it * 1_000) }
        assertEquals(listOf(0L, 60L, 120L), steps.filter { it.second == Step.ASK }.map { it.first })
        assertEquals(listOf(180L), steps.filter { it.second == Step.GIVE_UP }.map { it.first })
        assertEquals(Step.LEAVE, steps.last().second)
    }

    @Test fun somethingNewAfterAnEmptyTryStartsTheCountAgain() {
        val c = AiringCatchup.Continuation()
        assertEquals(Step.ASK, c.next(20 * min, start, end, start + 40 * min))
        assertEquals(Step.ASK, c.next(20 * min, start, end, start + 41 * min))
        assertEquals(Step.ASK, c.next(35 * min, start, end, start + 41 * min + 5_000))
    }

    @Test fun theLastMinutesAreAskedForButNotTheLastSeconds() {
        val c = AiringCatchup.Continuation()
        assertEquals(Step.WAIT, c.next(58 * min + 30_000, start, end, end))
        assertEquals(Step.ASK, c.next(58 * min + 30_000, start, end, end + min))
        assertEquals(Step.LEAVE, c.next(59 * min + 40_000, start, end, end + 5 * min))
    }
}
