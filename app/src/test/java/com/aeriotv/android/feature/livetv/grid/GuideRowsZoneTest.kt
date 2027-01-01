package com.aeriotv.android.feature.livetv.grid

import com.aeriotv.android.core.data.M3UChannel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

/** An event time without a zone in a channel's name is read in the app's zone, so rows belong to the zone they were made in. */
class GuideRowsZoneTest {
    private val before = TimeZone.getDefault()

    @After fun restore() = TimeZone.setDefault(before)

    private fun rowsIn(zone: String): GuideGridRows {
        TimeZone.setDefault(TimeZone.getTimeZone(zone))
        val start = Instant.parse("2027-01-01T12:00:00Z").toEpochMilli()
        val channel = M3UChannel(id = "m3u:1", name = "A vs B @ Jan 02 2027 8:00 PM", url = "http://x/1")
        // Cells are made when first asked for, so ask while this zone is in effect.
        return GuideGridRows(listOf(channel), null, start, start + 3 * 86_400_000L).also { it.cells(0) }
    }

    @Test fun `the event moves with the zone and the rows say which one`() {
        val central = rowsIn("GMT-06:00")
        val winnipeg = rowsIn("GMT-05:00")
        assertEquals(Instant.parse("2027-01-03T02:00:00Z").toEpochMilli(), central.cells(0)[1].startMillis)
        assertEquals(Instant.parse("2027-01-03T01:00:00Z").toEpochMilli(), winnipeg.cells(0)[1].startMillis)
        assertNotEquals(central.zoneId, winnipeg.zoneId)
    }
}
