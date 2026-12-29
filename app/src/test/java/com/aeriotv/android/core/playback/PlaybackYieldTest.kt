package com.aeriotv.android.core.playback

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaybackYieldTest {
    @Test
    fun `work runs to its end when nothing stops it`() = runTest {
        assertEquals("rows", PlaybackYield.unlessStopped({ false }) { delay(60_000); "rows" })
        assertEquals(60_000L, currentTime)
    }

    @Test
    fun `work that has begun is stopped soon after a channel opens`() = runTest {
        assertNull(PlaybackYield.unlessStopped({ currentTime >= 10_000 }) { delay(60_000); "rows" })
        assertTrue(currentTime <= 10_000 + PlaybackYield.POLL_MS)
    }

    @Test
    fun `nothing begins while it must stop`() = runTest {
        var began = false
        assertNull(PlaybackYield.unlessStopped({ true }) { began = true; "rows" })
        assertFalse(began)
    }

    @Test
    fun `a failure is passed on`() = runTest {
        val result = runCatching { PlaybackYield.unlessStopped({ false }) { error("database") } }
        assertEquals("database", result.exceptionOrNull()?.message)
    }

    @Test
    fun `cancelling the caller cancels the work`() = runTest {
        var ended = false
        val job = launch { PlaybackYield.unlessStopped({ false }) { delay(60_000); ended = true } }
        delay(1_000)
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
        assertFalse(ended)
    }
}
