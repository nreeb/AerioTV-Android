package com.aeriotv.android.core.data.vod

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoppableScanTest {

    @Test
    fun `cancelling the caller stops a scan that is blocked`() = runBlocking {
        val started = CompletableDeferred<Unit>()
        val stop = CountDownLatch(1)
        var stopped = false
        val job = async(Dispatchers.IO) {
            stoppable(onStop = { stop.countDown() }) {
                started.complete(Unit)
                stopped = stop.await(20, TimeUnit.SECONDS)
                throw IllegalStateException("interrupted")
            }
        }
        started.await()
        job.cancelAndJoin()
        assertTrue(stopped)
        assertTrue(job.isCancelled)
    }

    @Test
    fun `a scan that is not cancelled returns its result`() = runBlocking {
        assertEquals(7, stoppable(onStop = {}) { 7 })
    }

    @Test
    fun `a scan that fails by itself still says so`() = runBlocking {
        val failure = runCatching { stoppable<Int>(onStop = {}) { throw IllegalArgumentException("bad query") } }
        assertTrue(failure.exceptionOrNull() is IllegalArgumentException)
    }
}
