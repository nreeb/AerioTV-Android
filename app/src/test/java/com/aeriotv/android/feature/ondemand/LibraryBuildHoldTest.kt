package com.aeriotv.android.feature.ondemand

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryBuildHoldTest {
    private var holds = 0
    private var sleeps = 0

    private fun await(playing: () -> Boolean, wanted: () -> Boolean) = runBlocking {
        LibraryBuildHold.await(playing, wanted, sleep = { sleeps++ }, onHold = { holds++ })
    }

    @Test
    fun `it does not wait when nothing plays`() {
        await(playing = { false }, wanted = { false })
        assertEquals(0 to 0, holds to sleeps)
    }

    @Test
    fun `it waits until playback ends, and says so once`() {
        await(playing = { sleeps < 3 }, wanted = { false })
        assertEquals(1 to 3, holds to sleeps)
    }

    @Test
    fun `a screen that lists the library is not kept waiting`() {
        await(playing = { true }, wanted = { true })
        assertEquals(0 to 0, holds to sleeps)
    }

    @Test
    fun `opening one ends the wait while playback goes on`() {
        await(playing = { true }, wanted = { sleeps >= 2 })
        assertEquals(1 to 2, holds to sleeps)
    }
}
