package com.aeriotv.android.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone

class TimeZoneRulesTest {
    private val now = ms("2027-01-01T00:16:00Z")
    private val game = ms("2027-01-01T01:00:00Z") // 8:00 PM in Winnipeg

    private fun ms(iso: String) = Instant.parse(iso).toEpochMilli()
    private fun at(zone: TimeZone, t: Long) =
        SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = zone }.format(Date(t))

    /** North American summer time still on, as a device without the update has it. */
    private fun oldRules(id: String, hours: Int) =
        SimpleTimeZone(hours * 3_600_000, id, 2, 8, -1, 7_200_000, 10, 1, -1, 7_200_000)

    private val oldWinnipeg = oldRules("America/Winnipeg", -6)
    private val chicago = oldRules("America/Chicago", -6)

    @Test fun `old rules show the Winnipeg game an hour early`() =
        assertEquals("7:00 PM", at(oldWinnipeg, game))

    @Test fun `automatic corrects a device with old rules`() =
        assertEquals("8:00 PM", at(TimeZoneRules.zoneFor("system", oldWinnipeg, now), game))

    @Test fun `a device set to Chicago is left alone on automatic`() =
        assertSame(chicago, TimeZoneRules.zoneFor("system", chicago, now))

    @Test fun `Winnipeg picked by hand is right on a TV set to Chicago`() {
        val zone = TimeZoneRules.zoneFor("America/Winnipeg", chicago, now) { oldWinnipeg }
        assertEquals("8:00 PM", at(zone, game))
        assertEquals("8:00 PM", at(zone, ms("2027-07-02T01:00:00Z")))
    }

    @Test fun `the correction is found in summer too, before the clocks would change`() {
        val zone = TimeZoneRules.zoneFor("system", oldWinnipeg, ms("2027-10-31T12:00:00Z"))
        assertEquals("8:00 PM", at(zone, ms("2027-11-10T01:00:00Z")))
    }

    @Test fun `nothing is corrected before the change`() =
        assertSame(oldWinnipeg, TimeZoneRules.zoneFor("system", oldWinnipeg, ms("2026-10-31T12:00:00Z")))

    @Test fun `a device that has the new rules keeps its own zone`() {
        val updated = SimpleTimeZone(-5 * 3_600_000, "America/Winnipeg")
        assertSame(updated, TimeZoneRules.zoneFor("system", updated, now))
    }

    @Test fun `Edmonton and Vancouver moved too`() {
        assertEquals("7:00 PM", at(TimeZoneRules.zoneFor("system", oldRules("America/Edmonton", -7), now), game))
        assertEquals("6:00 PM", at(TimeZoneRules.zoneFor("system", oldRules("America/Vancouver", -8), now), game))
    }

    @Test fun `a fixed offset needs no rules`() {
        assertEquals("8:00 PM", at(TimeZoneRules.zoneFor("UTC-5", chicago, now), game))
        assertEquals("1:00 AM", at(TimeZoneRules.zoneFor("UTC", chicago, now), game))
        assertEquals("3:00 PM", at(TimeZoneRules.zoneFor("UTC+14", chicago, now), game))
    }

    @Test fun `java time reads every zone the app can set`() = TimeZoneRules.FIXED.forEach {
        val zone = TimeZoneRules.zoneFor(it, chicago, now)
        assertEquals(it, zone.getOffset(now), ZoneId.of(zone.id).rules.getOffset(Instant.ofEpochMilli(now)).totalSeconds * 1000)
    }

    @Test fun `every city is a real zone and has its own name`() {
        val ids = TimeZone.getAvailableIDs().toSet()
        assertTrue(TimeZoneRules.CITIES.filterNot { it in ids }.toString(), ids.containsAll(TimeZoneRules.CITIES))
        val all = TimeZoneRules.CITIES + TimeZoneRules.FIXED
        assertEquals(all.size, all.map(TimeZoneRules::label).toSet().size)
    }

    @Test fun `an unknown saved choice follows the device`() {
        assertTrue(!TimeZoneRules.isKnown("Mars/Base"))
        assertSame(chicago, TimeZoneRules.zoneFor("Mars/Base", chicago, now))
    }
}
