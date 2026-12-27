package com.aeriotv.android.core.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedStartClockTest {
    private val clock = FeedStartClock()
    private val kb = 1024L

    @Test fun waitForTheServerIsNotCounted() {
        assertEquals(0L, clock.flowingForMs(120_000))
        // Sony TV 2026-12-26: opened at 100 s here, first byte 20.5 s later.
        clock.onBytes(totalBytes = 1028 * kb, gapMs = 20_500, nowMs = 120_500)
        assertEquals(300L, clock.flowingForMs(120_800))
    }

    @Test fun aFewPacketsDoNotStartIt() {
        clock.onBytes(totalBytes = 1 * kb, gapMs = 500, nowMs = 100_500)
        assertEquals(0L, clock.flowingForMs(110_000))
        clock.onBytes(totalBytes = 64 * kb, gapMs = 19_500, nowMs = 120_000)
        assertEquals(1_000L, clock.flowingForMs(121_000))
    }

    @Test fun shortSilencesKeepTheStart() {
        clock.onBytes(totalBytes = 64 * kb, gapMs = 100, nowMs = 100_000)
        clock.onBytes(totalBytes = 900 * kb, gapMs = 9_500, nowMs = 109_500)
        assertEquals(15_000L, clock.flowingForMs(115_000))
    }

    @Test fun aSecondSourceAfterALongSilenceStartsItAgain() {
        clock.onBytes(totalBytes = 200 * kb, gapMs = 2_000, nowMs = 102_000)
        clock.onBytes(totalBytes = 210 * kb, gapMs = 22_000, nowMs = 124_000)
        assertEquals(1_000L, clock.flowingForMs(125_000))
    }

    @Test fun onlyOncePerTune() {
        clock.onBytes(totalBytes = 200 * kb, gapMs = 100, nowMs = 100_000)
        clock.onBytes(totalBytes = 300 * kb, gapMs = 13_000, nowMs = 113_000)
        clock.onBytes(totalBytes = 400 * kb, gapMs = 13_000, nowMs = 126_000)
        assertEquals(15_000L, clock.flowingForMs(128_000))
    }

    @Test fun aNewConnectionBeginsAtZero() {
        clock.onBytes(totalBytes = 200 * kb, gapMs = 100, nowMs = 100_000)
        clock.onBytes(totalBytes = 300 * kb, gapMs = 13_000, nowMs = 113_000)
        clock.reset()
        assertEquals(0L, clock.flowingForMs(114_000))
        clock.onBytes(totalBytes = 200 * kb, gapMs = 100, nowMs = 115_000)
        clock.onBytes(totalBytes = 300 * kb, gapMs = 13_000, nowMs = 128_000)
        assertEquals(1_000L, clock.flowingForMs(129_000))
    }
}
