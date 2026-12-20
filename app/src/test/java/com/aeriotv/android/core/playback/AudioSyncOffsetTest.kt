package com.aeriotv.android.core.playback

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AudioSyncOffsetTest {

    private val surroundSink = Any()
    private val tileSink = Any()

    @Before @After fun clear() {
        AudioSyncOffset.noteSinkOutput(surroundSink, false)
        AudioSyncOffset.noteSinkOutput(tileSink, false)
        AudioSyncOffset.sessionMs = 0L
        AudioSyncOffset.surroundMs = 0L
    }

    @Test fun `a stereo channel ignores the saved surround value`() {
        AudioSyncOffset.surroundMs = 200L
        AudioSyncOffset.noteSinkOutput(tileSink, false)
        assertFalse(AudioSyncOffset.surroundOut.value)
        assertEquals(0L, AudioSyncOffset.offsetFor(bitstream = false))
        assertEquals(200L, AudioSyncOffset.offsetFor(bitstream = true))
    }

    @Test fun `the slider edits the surround value on a passthrough channel`() {
        AudioSyncOffset.noteSinkOutput(surroundSink, true)
        AudioSyncOffset.activeMs = 300L
        assertEquals(300L, AudioSyncOffset.surroundMs)
        assertEquals(0L, AudioSyncOffset.sessionMs)
    }

    @Test fun `the slider edits the session value on a stereo channel`() {
        AudioSyncOffset.surroundMs = 300L
        AudioSyncOffset.activeMs = -100L
        assertEquals(-100L, AudioSyncOffset.sessionMs)
        assertEquals(300L, AudioSyncOffset.surroundMs)
    }

    @Test fun `a PCM tile sink does not hide a playing surround channel`() {
        AudioSyncOffset.noteSinkOutput(surroundSink, true)
        AudioSyncOffset.noteSinkOutput(tileSink, false)
        assertTrue(AudioSyncOffset.surroundOut.value)
    }

    @Test fun `switching the surround sink to stereo clears the flag`() {
        AudioSyncOffset.noteSinkOutput(surroundSink, true)
        AudioSyncOffset.noteSinkOutput(surroundSink, false)
        assertFalse(AudioSyncOffset.surroundOut.value)
    }

    @Test fun `values are clamped to one second either way`() {
        AudioSyncOffset.surroundMs = 5_000L
        AudioSyncOffset.sessionMs = -5_000L
        assertEquals(AudioSyncOffset.MAX_MS, AudioSyncOffset.surroundMs)
        assertEquals(AudioSyncOffset.MIN_MS, AudioSyncOffset.sessionMs)
    }
}
