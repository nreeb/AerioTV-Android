package com.aeriotv.android.core.playback.blackout

import org.junit.Assert.assertEquals
import org.junit.Test

class BlackoutAutoWatchTest {

    private fun frames(step: Int, base: Int): List<LumaFrame> = List(4) { n ->
        LumaFrame(16, 9, ByteArray(16 * 9) { i -> (base + n * step + i % 3).coerceIn(0, 255).toByte() })
    }

    private val still = frames(step = 0, base = 40)
    private val drifting = frames(step = 2, base = 40)
    private val otherStill = frames(step = 0, base = 200)
    private val moving = frames(step = 20, base = 40)

    /** The looks, counted from 1 and 10 s apart, on which the feeds would be tried. */
    private fun walks(w: BlackoutAutoWatch, looks: List<List<LumaFrame>>, fromMs: Long = 0) =
        looks.withIndex().filter { (i, f) -> w.observe(f, fromMs + i * 10_000L) }.map { it.index + 1 }

    @Test fun aMovingPictureIsNeverActedOn() =
        assertEquals(emptyList<Int>(), walks(BlackoutAutoWatch(), List(30) { moving }))

    @Test fun aStillPictureHasToLast() =
        assertEquals(listOf(3), walks(BlackoutAutoWatch(), List(4) { still }))

    @Test fun aDriftingPictureHasToLastLonger() {
        assertEquals(listOf(7), walks(BlackoutAutoWatch(), List(8) { drifting }))
        assertEquals("one drifting look is enough for that", listOf(7), walks(BlackoutAutoWatch(), listOf(still, drifting) + List(6) { still }))
    }

    @Test fun anotherPictureOrMotionStartsTheCountAgain() {
        assertEquals(listOf(5), walks(BlackoutAutoWatch(), listOf(still, still, otherStill, otherStill, otherStill)))
        assertEquals(listOf(6), walks(BlackoutAutoWatch(), listOf(still, still, moving, still, still, still)))
    }

    @Test fun anotherFeedStartsTheCountAgain() {
        val w = BlackoutAutoWatch()
        walks(w, listOf(still, still))
        w.reset()
        assertEquals(listOf(3), walks(w, List(3) { still }))
    }

    @Test fun afterSwitchingItWaitsAMinute() {
        val w = BlackoutAutoWatch()
        w.onWalkDone(found = true, nowMs = 0)
        assertEquals("looks 1 to 6 are inside the wait", listOf(9), walks(w, List(10) { still }))
    }

    @Test fun whenNothingWasBetterItLooksAgainAfterTenMinutes() {
        val w = BlackoutAutoWatch()
        w.onWalkDone(found = false, nowMs = 0)
        assertEquals(listOf(63), walks(w, List(64) { still }))
    }
}
