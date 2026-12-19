package com.aeriotv.android.core.media.requests

import android.content.Context
import org.robolectric.RuntimeEnvironment
import com.aeriotv.android.core.media.MediaScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The ready board and the notify setting as stored on the device. */
@RunWith(RobolectricTestRunner::class)
class RequestStoreTest {
    private lateinit var store: RequestStore

    @Before
    fun setUp() = runBlocking {
        MediaScope.setPerProfile(false)
        store = RequestStore(RuntimeEnvironment.getApplication())
        store.clearBoard()
        store.setNotify(true)
    }

    @Test
    fun `an empty store has an empty board and tells the person`() = runBlocking {
        assertEquals(ReadyBoard(), store.board.first())
        assertTrue(store.notify.first())
    }

    @Test
    fun `board changes are kept and read back`() = runBlocking {
        val title = RequestedTitle(1, true, "Glass Orchard", 2026, "/p.png", readyAtMs = 5)
        store.edit { it.copy(waiting = setOf("tv:2"), ready = listOf(title)) }
        store.edit { it.copy(dismissed = it.dismissed + "movie:3") }
        assertEquals(ReadyBoard(setOf("tv:2"), listOf(title), setOf("movie:3")), store.board.first())
        store.clearBoard()
        assertEquals(ReadyBoard(), store.board.first())
    }

    @Test
    fun `notifications can be turned off`() = runBlocking {
        store.setNotify(false)
        assertFalse(store.notify.first())
    }
}
