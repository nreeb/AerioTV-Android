package com.aeriotv.android.feature.livetv.grid

import com.aeriotv.android.core.data.EPGProgramme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Channel Preview banner's "min left". */
class PreviewTimeLeftTest {

    private val now = 1_700_000_000_000L
    private val minute = 60_000L

    private fun slot(from: Long, to: Long, empty: Boolean = false) = EPGProgramme(
        channelId = "c1",
        title = "Channel 1",
        description = "",
        startMillis = now + from * minute,
        endMillis = now + to * minute,
        category = "",
        isPlaceholder = empty,
    )

    @Test fun aProgramOnNowSaysWhatIsLeft() {
        assertEquals("15 min left", previewTimeLeft(slot(-30, 15), now))
        assertEquals("1 h 30 min left", previewTimeLeft(slot(-30, 90), now))
        assertEquals("1 min left", previewTimeLeft(slot(-30, 0).copy(endMillis = now + 5_000), now))
    }

    @Test fun aProgramThatIsNotOnSaysNothing() {
        assertNull(previewTimeLeft(slot(5, 30), now))
        assertNull(previewTimeLeft(slot(-30, 0), now))
    }

    @Test fun anEmptySlotSaysNothing() {
        assertNull(previewTimeLeft(slot(-30, 60 * 24 * 60 + 13, empty = true), now))
        assertNull(previewTimeLeft(slot(-30, 15, empty = true), now))
    }
}
