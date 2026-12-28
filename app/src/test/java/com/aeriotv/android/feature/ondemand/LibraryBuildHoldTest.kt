package com.aeriotv.android.feature.ondemand

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryBuildHoldTest {
    private val holds = mutableListOf<Boolean>()
    private var started = 0
    private var finished = 0

    private suspend fun TestScope.build(mustWait: () -> Boolean) =
        LibraryBuildHold.run(mustWait, onHold = { holds += it }) {
            started++
            delay(BUILD_MS)
            finished++
            currentTime
        }

    @Test
    fun `it runs at once when nothing plays`() = runTest {
        assertEquals(BUILD_MS, build { false })
        assertEquals(emptyList<Boolean>(), holds)
    }

    @Test
    fun `it waits until playback ends, and says so once`() = runTest {
        assertEquals(60_000 + BUILD_MS, build { currentTime < 60_000 })
        assertEquals(listOf(false), holds)
        assertEquals(1, started)
    }

    @Test
    fun `a channel that starts stops it, and it starts over afterwards`() = runTest {
        assertEquals(90_000 + BUILD_MS, build { currentTime in 10_000 until 90_000 })
        assertEquals(listOf(true), holds)
        assertEquals(2 to 1, started to finished)
    }

    @Test
    fun `a failed build is reported, not tried again`() = runTest {
        val result = runCatching { LibraryBuildHold.run({ false }) { started++; error("database") } }
        assertEquals("database", result.exceptionOrNull()?.message)
        assertEquals(1, started)
    }

    @Test
    fun `newer settings end the wait and the build`() = runTest {
        for (mustWait in listOf({ true }, { false })) {
            val job = launch { build(mustWait) }
            delay(5_000)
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

    private companion object {
        const val BUILD_MS = 50_000L
    }
}
