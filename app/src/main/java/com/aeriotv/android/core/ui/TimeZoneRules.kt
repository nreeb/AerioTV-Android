package com.aeriotv.android.core.ui

import java.util.TimeZone

/**
 * Which time zone the app shows times in: the device's, or the one picked in
 * Settings > Appearance > Time Zone. Pure, for the tests; [AppTimeZone] puts
 * the answer into effect.
 *
 * A device knows a zone's rules only as well as its last system update. When
 * a place changes its clocks, a TV that gets no more updates shows every
 * program an hour off there, and picking the same city by name would use the
 * same old rules. [MOVED] carries what such a device is missing.
 */
object TimeZoneRules {
    /** Follow the device. */
    const val AUTOMATIC = "system"

    private const val HOUR_MS = 3_600_000
    private const val FIXED_PREFIX = "UTC"

    /** A place that now keeps one offset from UTC all year, and since when. */
    private class Moved(val offsetHours: Int, val sinceMs: Long)

    /**
     * Places that stopped changing their clocks, from the IANA time zone data:
     * the difference between release 2024a and 2026f for 2025 to 2028. Cuba's
     * and Moldova's changes are left out, those still have summer time.
     * Each offset was already in use there since March 2026, as summer time, so
     * it is right for the guide's past days too. Only the time of a recording
     * from an earlier winter reads an hour late on a device with old rules.
     */
    private val MOVED: Map<String, Moved> = buildMap {
        val central = Moved(-5, 1_793_516_400_000L) // 2026-11-01 07:00 UTC
        listOf("America/Winnipeg", "America/Rainy_River", "Canada/Central").forEach { put(it, central) }
        val mountain = Moved(-6, 1_793_520_000_000L) // 2026-11-01 08:00 UTC
        listOf("America/Edmonton", "America/Yellowknife", "America/Inuvik", "Canada/Mountain").forEach { put(it, mountain) }
        val pacific = Moved(-7, 1_793_523_600_000L) // 2026-11-01 09:00 UTC
        listOf("America/Vancouver", "Canada/Pacific").forEach { put(it, pacific) }
    }

    /** The cities offered by hand, as IANA ids every supported Android knows. */
    val CITIES: List<String> = listOf(
        "Pacific/Honolulu", "America/Anchorage", "America/Los_Angeles", "America/Vancouver",
        "America/Phoenix", "America/Denver", "America/Edmonton", "America/Regina", "America/Mexico_City",
        "America/Chicago", "America/Winnipeg", "America/Bogota", "America/Panama", "America/New_York",
        "America/Toronto", "America/Halifax", "America/Puerto_Rico", "America/St_Johns",
        "America/Sao_Paulo", "America/Argentina/Buenos_Aires", "Europe/London", "Europe/Dublin",
        "Europe/Lisbon", "Europe/Madrid", "Europe/Paris", "Europe/Berlin", "Europe/Rome",
        "Europe/Amsterdam", "Europe/Stockholm", "Europe/Warsaw", "Africa/Lagos", "Africa/Cairo",
        "Africa/Johannesburg", "Europe/Athens", "Europe/Bucharest", "Europe/Istanbul", "Europe/Moscow",
        "Asia/Dubai", "Asia/Karachi", "Asia/Kolkata", "Asia/Dhaka", "Asia/Bangkok", "Asia/Singapore",
        "Asia/Hong_Kong", "Asia/Manila", "Australia/Perth", "Asia/Tokyo", "Asia/Seoul",
        "Australia/Adelaide", "Australia/Brisbane", "Australia/Sydney", "Pacific/Auckland",
    )

    /** "UTC-11" to "UTC+14", for a place whose rules neither the device nor the app knows. */
    val FIXED: List<String> = (-11..14).map { fixedId(it) }

    private fun fixedId(hours: Int) = when {
        hours == 0 -> FIXED_PREFIX
        hours > 0 -> "$FIXED_PREFIX+$hours"
        else -> "$FIXED_PREFIX$hours"
    }

    fun isKnown(choice: String): Boolean = choice == AUTOMATIC || choice in CITIES || choice in FIXED

    /** "Winnipeg", "St. John's", "UTC-5". */
    fun label(choice: String): String = when (choice) {
        AUTOMATIC -> "Automatic"
        "America/St_Johns" -> "St. John's"
        "America/Sao_Paulo" -> "S\u00e3o Paulo"
        else -> choice.substringAfterLast('/').replace('_', ' ')
    }

    /**
     * The zone to show times in. [device] is the device's own zone; [lookup]
     * gives the device's rules for an id.
     */
    fun zoneFor(
        choice: String,
        device: TimeZone,
        nowMs: Long,
        lookup: (String) -> TimeZone = { TimeZone.getTimeZone(it) },
    ): TimeZone = when (choice) {
        in FIXED -> fixed(choice.removePrefix(FIXED_PREFIX).ifEmpty { "0" }.toInt())
        in CITIES -> corrected(lookup(choice), nowMs)
        else -> corrected(device, nowMs)
    }

    /** [zone] itself, unless the device's rules for it are out of date. */
    private fun corrected(zone: TimeZone, nowMs: Long): TimeZone {
        val moved = MOVED[zone.id] ?: return zone
        if (nowMs < moved.sinceMs) return zone
        // Both halves of the year: in summer old rules give the right offset
        // today and the wrong one for a program after the clocks change.
        val right = moved.offsetHours * HOUR_MS
        val current = (0..12).all { zone.getOffset(moved.sinceMs + it * MONTH_MS) == right }
        return if (current) zone else fixed(moved.offsetHours)
    }

    private const val MONTH_MS = 30L * 24 * HOUR_MS

    /** "GMT-05:00": an id java.time can read too, which a made-up one is not. */
    private fun fixed(hours: Int): TimeZone = TimeZone.getTimeZone(
        if (hours == 0) "UTC" else String.format(java.util.Locale.US, "GMT%s%02d:00", if (hours < 0) "-" else "+", kotlin.math.abs(hours)),
    )
}
