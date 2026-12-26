package com.aeriotv.android.core.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CatchupStartOverTest {
    private val news = "7|1000"
    private val film = "8|2000"

    @Before fun nothingAskedFor() {
        CatchupStartOver.opening("none")
    }

    @Test fun theProgramAskedForStartsOverOnce() {
        CatchupStartOver.request(news)
        CatchupStartOver.opening(news)
        assertTrue(CatchupStartOver.take(news))
        assertFalse("the next time it resumes", CatchupStartOver.take(news))
    }

    @Test fun aPlainWatchResumes() {
        CatchupStartOver.opening(news)
        assertFalse(CatchupStartOver.take(news))
    }

    @Test fun aRequestWhosePlayerNeverCameDoesNotReachALaterWatch() {
        CatchupStartOver.request(news)
        CatchupStartOver.opening(news)
        // Canceled here: no player took it. Then Watch.
        CatchupStartOver.opening(news)
        assertFalse(CatchupStartOver.take(news))
    }

    @Test fun anotherProgramOpeningDropsIt() {
        CatchupStartOver.request(news)
        CatchupStartOver.opening(film)
        assertFalse(CatchupStartOver.take(film))
        assertFalse(CatchupStartOver.take(news))
    }

    @Test fun onlyAPositionWorthResumingOffersIt() {
        val hour = 3_600_000L
        assertFalse(CatchupResumeStore.isResumable(30_000L, hour))
        assertTrue(CatchupResumeStore.isResumable(600_000L, hour))
        assertFalse(CatchupResumeStore.isResumable(hour - 60_000L, hour))
    }
}
