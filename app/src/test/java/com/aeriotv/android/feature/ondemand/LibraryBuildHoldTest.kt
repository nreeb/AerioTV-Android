package com.aeriotv.android.feature.ondemand

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryBuildHoldTest {
    private val holds = mutableListOf<Boolean>()
    @Volatile private var playing = false
    private var started = 0
    private var finished = 0

    private suspend fun build(buildMs: Long = 0) =
        LibraryBuildHold.run({ playing }, onHold = { holds += it }) {
            started++
            delay(buildMs)
            finished++
            "library"
        }

    @Test
    fun `it runs at once when nothing plays`() = runBlocking {
        assertEquals("library", build())
        assertEquals(emptyList<Boolean>(), holds)
    }

    @Test
    fun `it waits until playback ends, and says so once`() = runBlocking {
        playing = true
        val job = launch { build() }
        delay(LibraryBuildHold.POLL_MS * 3)
        assertEquals(0, started)
        playing = false
        job.join()
        assertEquals(listOf(false), holds)
        assertEquals(1 to 1, started to finished)
    }

    @Test
    fun `a channel that starts stops it, and it starts over afterwards`() = runBlocking {
        val job = launch { build(buildMs = LibraryBuildHold.POLL_MS * 4) }
        delay(100)
        playing = true
        delay(LibraryBuildHold.POLL_MS * 6)
        assertEquals(listOf(true), holds)
        assertEquals(1 to 0, started to finished)
        playing = false
        job.join()
        assertEquals(2 to 1, started to finished)
    }

    @Test
    fun `a failed build is reported, not tried again`() = runBlocking {
        val result = runCatching { LibraryBuildHold.run<Unit>({ false }) { started++; error("database") } }
        assertEquals("database", result.exceptionOrNull()?.message)
        assertEquals(1, started)
    }

    @Test
    fun `newer settings end the wait and the build`() = runBlocking {
        for (wait in listOf(true, false)) {
            playing = wait
            val job = launch { build(buildMs = 60_000) }
            delay(100)
            job.cancelAndJoin()
            assertTrue(job.isCancelled)
        }
        assertEquals(0, finished)
    }

    @Test
    fun `only staying on a library page or the Multiview picker goes ahead of playback`() {
        fun wait(playing: Boolean = true, shownForMs: Long? = null, pickerOpen: Boolean = false) =
            LibraryBuildHold.mustWait(playing, shownForMs, pickerOpen)
        assertTrue(wait())
        assertTrue(wait(shownForMs = 0))
        assertTrue(wait(shownForMs = LibraryBuildHold.VISIT_MS - 1))
        assertFalse(wait(shownForMs = LibraryBuildHold.VISIT_MS))
        assertFalse(wait(pickerOpen = true))
        assertFalse(wait(playing = false))
    }
}
