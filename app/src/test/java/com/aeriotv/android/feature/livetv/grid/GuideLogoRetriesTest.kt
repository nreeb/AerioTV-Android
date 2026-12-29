package com.aeriotv.android.feature.livetv.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GuideLogoRetriesTest {
    private val none = emptyList<String>()

    @Test fun aFailedLogoComesBackOnceAfterItsWait() {
        val r = GuideLogoRetries(listOf(10, 20))
        assertEquals(10L, r.failed("a", now = 100))
        assertEquals(none, r.takeDue(109))
        assertEquals(listOf("a"), r.takeDue(110))
        assertEquals(none, r.takeDue(1_000))
    }

    @Test fun theWaitsGrowAndThenStop() {
        val r = GuideLogoRetries(listOf(10, 20))
        r.failed("a", 0)
        r.takeDue(10)
        assertEquals(20L, r.failed("a", 10))
        assertEquals(listOf("a"), r.takeDue(30))
        assertNull(r.failed("a", 30))
        assertEquals(none, r.takeDue(Long.MAX_VALUE))
    }

    @Test fun aLogoThatLoadedIsNotAskedForAgainAndStartsOver() {
        val r = GuideLogoRetries(listOf(10, 20))
        r.failed("a", 0)
        r.forget("a")
        assertEquals(none, r.takeDue(10))
        assertEquals(10L, r.failed("a", 10))
    }

    @Test fun openingTheGuideAgainStartsOver() {
        val r = GuideLogoRetries(listOf(10))
        r.failed("a", 0)
        assertNull(r.failed("a", 0))
        r.clear()
        assertEquals(none, r.takeDue(100))
        assertEquals(10L, r.failed("a", 100))
    }

    @Test fun aTimerFromBeforeTheGuideWasOpenedAgainDoesNotCutTheNewWaitShort() {
        val r = GuideLogoRetries(listOf(10))
        r.failed("a", 0)
        r.clear()
        r.failed("a", 5)
        assertEquals(none, r.takeDue(10))
        assertEquals(listOf("a"), r.takeDue(15))
    }

    @Test fun onlyTheLogosWhoseWaitIsOverComeBack() {
        val r = GuideLogoRetries(listOf(10))
        r.failed("a", 0)
        r.failed("b", 5)
        assertEquals(listOf("a"), r.takeDue(10))
        assertEquals(listOf("b"), r.takeDue(15))
    }
}
