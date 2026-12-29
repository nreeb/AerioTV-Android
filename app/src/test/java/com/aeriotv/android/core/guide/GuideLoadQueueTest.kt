package com.aeriotv.android.core.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideLoadQueueTest {
    private val keys = (1..10).map { "c$it" }

    @Test
    fun rowsOnScreenGoFirst() {
        val queue = GuideLoadQueue(keys)
        assertEquals(listOf("c8", "c9"), queue.next(visible = listOf("c8", "c9"), chunk = 3))
        assertEquals(listOf("c1", "c2", "c3"), queue.next(visible = listOf("c8", "c9"), chunk = 3))
    }

    @Test
    fun eachKeyIsReadOnceAndLoadedOnesAreSkipped() {
        val queue = GuideLoadQueue(keys + "c1", loaded = listOf("c1", "c2"))
        val read = ArrayList<String>()
        while (!queue.isEmpty) read += queue.next(visible = listOf("c2", "c5"), chunk = 4)
        assertEquals((keys - listOf("c1", "c2")).sorted(), read.sorted())
    }

    @Test
    fun emptyOnceEverythingWasHandedOut() {
        val queue = GuideLoadQueue(listOf("c1"))
        queue.next(emptyList(), 5)
        assertTrue(queue.isEmpty)
    }

    @Test
    fun aStoppedReadGoesFirstWhenLoadingGoesOn() {
        val queue = GuideLoadQueue(keys)
        val stopped = queue.next(emptyList(), 3)
        assertFalse(queue.holdsAny(stopped))
        queue.putBack(stopped)
        assertTrue(queue.holdsAny(stopped))
        assertEquals(keys, ArrayList<String>().apply { while (!queue.isEmpty) addAll(queue.next(emptyList(), 4)) })
    }

    @Test
    fun aRequestIsKeptUntilAnsweredAndTheWatchedChannelStays() {
        GuideRowRequests.playing = "c1"
        GuideRowRequests.ask("c5")
        assertEquals(listOf("c1", "c5"), GuideRowRequests.wanted())
        GuideRowRequests.answered(listOf("c1", "c5"))
        assertEquals(listOf("c1"), GuideRowRequests.wanted())
        GuideRowRequests.playing = null
    }
}
