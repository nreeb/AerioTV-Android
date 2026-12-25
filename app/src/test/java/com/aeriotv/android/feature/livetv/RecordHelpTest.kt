package com.aeriotv.android.feature.livetv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Only ways to record that the playlist offers are named. */
class RecordHelpTest {
    @Test
    fun aPlaylistWithoutAServerThatRecordsNamesNoPlayerButtonAndNoSchedule() {
        val titles = RecordHelp.ways(toServer = false).map { it.first }
        assertFalse("While watching" in titles)
        assertTrue(RecordHelp.ways(toServer = false).any { "can't schedule ahead" in it.second })
        assertTrue("While watching" in RecordHelp.ways(toServer = true).map { it.first })
        assertFalse("player" in RecordHelp.noRecordings(canRecord = true, toServer = false, isTv = false))
        assertTrue("player" in RecordHelp.noRecordings(canRecord = true, toServer = true, isTv = false))
    }

    @Test
    fun theTvNamesTheRemote() {
        assertEquals(
            "To record, hold Select on a channel or guide program and choose Record, or use the Record button in the player.",
            RecordHelp.noRecordings(canRecord = true, toServer = true, isTv = true),
        )
    }

    @Test
    fun anAccountThatMayNotRecordIsToldSo() {
        assertEquals("Your account can't schedule recordings.", RecordHelp.noRecordings(canRecord = false, toServer = false, isTv = true))
    }
}
