package com.aeriotv.android.core.app

import com.aeriotv.android.core.app.LaunchQueue.Work
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchQueueTest {
    private val realClock = LaunchQueue.now
    private val events = mutableListOf<String>()

    @After
    fun reset() {
        LaunchQueue.oneAtATime = false
        LaunchQueue.now = realClock
    }

    private fun queueTest(oneAtATime: Boolean = true, body: suspend TestScope.() -> Unit) = runTest {
        LaunchQueue.oneAtATime = oneAtATime
        LaunchQueue.now = { currentTime }
        body()
    }

    private fun TestScope.piece(
        work: Work,
        ms: Long = 10_000,
        mustWait: () -> Boolean = { false },
        wanted: () -> Boolean = { false },
    ) = launch {
        LaunchQueue.run(work, mustWait, wanted) {
            events += "+${work.name}"
            delay(ms)
            events += "-${work.name}"
        }
    }

    @Test
    fun `pieces run one at a time, in the order of their importance`() = queueTest {
        val jobs = listOf(piece(Work.CHANNELS), piece(Work.HOME_ROW), piece(Work.MOVIES), piece(Work.GUIDE))
        jobs.forEach { it.join() }
        assertEquals(
            listOf("+CHANNELS", "-CHANNELS", "+GUIDE", "-GUIDE", "+MOVIES", "-MOVIES", "+HOME_ROW", "-HOME_ROW"),
            events,
        )
    }

    @Test
    fun `other devices keep running them together`() = queueTest(oneAtATime = false) {
        val jobs = listOf(piece(Work.CHANNELS), piece(Work.MOVIES))
        jobs.forEach { it.join() }
        assertEquals(listOf("+CHANNELS", "+MOVIES", "-CHANNELS", "-MOVIES"), events)
    }

    @Test
    fun `wanted work does not wait for a turn, and others wait for it`() = queueTest {
        val first = piece(Work.CHANNELS)
        delay(1_000)
        val wanted = piece(Work.MOVIES, ms = 30_000, wanted = { true })
        val last = piece(Work.GUIDE)
        listOf(first, wanted, last).forEach { it.join() }
        assertEquals(listOf("+CHANNELS", "+MOVIES", "-CHANNELS", "-MOVIES", "+GUIDE", "-GUIDE"), events)
    }

    @Test
    fun `the guide on screen never waits, and others wait for it`() = queueTest {
        val place = LaunchQueue.Place()
        place.start(Work.STORED_GUIDE)
        val channels = piece(Work.CHANNELS)
        delay(20_000)
        assertEquals(emptyList<String>(), events)
        place.finish()
        place.finish()
        channels.join()
        assertEquals(listOf("+CHANNELS", "-CHANNELS"), events)
    }

    @Test
    fun `work held by playback does not keep the others waiting`() = queueTest {
        val held = piece(Work.CHANNELS, mustWait = { currentTime < 60_000 })
        val free = piece(Work.MOVIES)
        free.join()
        assertTrue(currentTime < 60_000)
        held.join()
        assertEquals(listOf("+MOVIES", "-MOVIES", "+CHANNELS", "-CHANNELS"), events)
    }

    @Test
    fun `a channel that starts stops the work, which starts over afterwards`() = queueTest {
        val holds = mutableListOf<Boolean>()
        var runs = 0
        val playing = { currentTime in 10_000L until 50_000L }
        val result = LaunchQueue.run(Work.GUIDE, playing, onHold = holds::add) {
            runs++
            runCatching { delay(20_000); "guide" }
        }
        assertEquals("guide", result.getOrNull())
        assertEquals(2, runs)
        assertEquals(listOf(true), holds)
        assertTrue(currentTime >= 70_000)
    }

    @Test
    fun `work waits until playback ends, and says so once`() = queueTest {
        val holds = mutableListOf<Boolean>()
        LaunchQueue.run(Work.GUIDE, { currentTime < 60_000 }, onHold = holds::add) { "guide" }
        assertEquals(listOf(false), holds)
        assertTrue(currentTime >= 60_000)
    }

    @Test
    fun `a failure is passed on, once, and frees the turn`() = queueTest {
        var runs = 0
        val result = runCatching { LaunchQueue.run(Work.GUIDE) { runs++; error("database") } }
        assertEquals("database", result.exceptionOrNull()?.message)
        assertEquals(1, runs)
        assertEquals("next", LaunchQueue.run(Work.MOVIES) { "next" })
    }

    @Test
    fun `cancelled work, waiting or running, frees its place`() = queueTest {
        val running = piece(Work.CHANNELS, ms = 60_000)
        delay(1_000)
        val waiting = piece(Work.GUIDE)
        delay(1_000)
        waiting.cancelAndJoin()
        running.cancelAndJoin()
        val from = currentTime
        LaunchQueue.awaitIdle()
        assertEquals(from, currentTime)
    }

    @Test
    fun `a piece that hangs does not block the others for good`() = queueTest {
        val stuck = piece(Work.CHANNELS, ms = Long.MAX_VALUE / 2)
        delay(1_000)
        piece(Work.MOVIES).join()
        assertTrue(currentTime >= LaunchQueue.MAX_WAIT_FOR_TURN_MS)
        assertTrue("-MOVIES" in events)
        stuck.cancelAndJoin()
    }

    @Test
    fun `work in small steps waits for the queue to empty`() = queueTest {
        val jobs = listOf(piece(Work.CHANNELS), piece(Work.MOVIES))
        delay(1_000)
        LaunchQueue.awaitIdle()
        assertTrue("-MOVIES" in events)
        jobs.forEach { it.join() }
    }
}
