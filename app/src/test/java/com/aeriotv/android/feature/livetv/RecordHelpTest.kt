package com.aeriotv.android.feature.livetv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Only ways to record that the playlist offers are named. */
class RecordHelpTest {
    @Test
    fun schedulingIsNamedOnlyWithAServerThatRecordsAndThePlayerAlways() {
        assertTrue(RecordHelp.ways(toServer = false).any { "can't schedule ahead" in it.second })
        assertFalse(RecordHelp.ways(toServer = true).any { "can't schedule ahead" in it.second })
        for (server in listOf(true, false)) assertTrue("While watching" in RecordHelp.ways(server).map { it.first })
        assertTrue("player" in RecordHelp.noRecordings(canRecord = true, isTv = false))
    }

    @Test
    fun theTvNamesTheRemote() {
        assertEquals(
            "To record, hold OK on a channel or guide program and choose Record, or use the Record button in the player.",
            RecordHelp.noRecordings(canRecord = true, isTv = true),
        )
    }

    @Test
    fun anAccountThatMayNotRecordIsToldSo() {
        assertEquals("Your account can't schedule recordings.", RecordHelp.noRecordings(canRecord = false, isTv = true))
    }
}
