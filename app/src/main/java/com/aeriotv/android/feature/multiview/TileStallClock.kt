package com.aeriotv.android.feature.multiview

import com.aeriotv.android.core.playback.LiveNoProgressPolicy

/**
 * How long a live tile has been buffering without getting anywhere, for the
 * tile's stall watchdog.
 *
 * A server that has sent nothing yet is still looking for a working source.
 * Opening the channel again then starts that search again: with a server
 * that needed 20 s, a tile dropped its connection at 15 s, showed "Playback
 * Problem" at 35 s, and the card's own retries after 5, 10 and 20 s cut the
 * next ones off, so a picture that was ready after 21 s came after 76 to
 * 108 s (TV emulator, 2026-12-27). So a silent start gets the time the full
 * player gives one, and the shorter limit counts from when the feed flows.
 * Every opening starts afresh: a tile moved from a silent channel to another
 * must not give the new one only what was left.
 *
 * Pure logic so it is unit tested. One per player; the caller polls it.
 */
class TileStallClock {
    private var openedAtMs = 0L
    private var sinceMs = 0L
    private var bufferedAtMs = 0L

    /** This opening has delivered a feed, or has played. */
    private var started = false

    /** What is wrong, and for how long; null while the tile may go on. */
    data class Stall(val stalledMs: Long, val nothingCame: Boolean)

    /** The tile plays, is paused, or something else owns its recovery. */
    fun onNotBuffering(openedAtMs: Long, ready: Boolean) {
        follow(openedAtMs)
        if (ready) started = true
        sinceMs = 0L
    }

    /**
     * @param openedAtMs when the channel was last opened, to tell openings apart.
     * @param bufferedMs media ahead of the playhead.
     * @param feedBytes bytes delivered since that opening.
     */
    fun onBuffering(nowMs: Long, openedAtMs: Long, bufferedMs: Long, feedBytes: Long): Stall? {
        follow(openedAtMs)
        val begins = !started && feedBytes >= LiveNoProgressPolicy.MIN_FLOWING_BYTES
        if (begins) started = true
        if (sinceMs == 0L || begins || bufferedMs > bufferedAtMs + GROWTH_MS) {
            sinceMs = nowMs
            bufferedAtMs = bufferedMs
            return null
        }
        val stalledMs = nowMs - sinceMs
        if (stalledMs < if (started) STALL_MS else SILENT_START_MS) return null
        sinceMs = 0L
        return Stall(stalledMs, nothingCame = !started)
    }

    private fun follow(openedAtMs: Long) {
        if (openedAtMs == this.openedAtMs) return
        this.openedAtMs = openedAtMs
        started = false
        sinceMs = 0L
    }

    companion object {
        /** Above the Dispatcharr proxy's measured 8 to 9.5 s burst cadence. */
        const val STALL_MS = 15_000L

        /** The full player's limit for a channel that sends nothing. */
        const val SILENT_START_MS = 50_000L

        /** Read timeout of a tile's connection, the full player's. Above
         *  [SILENT_START_MS], or the connection would end before the wait. */
        const val READ_TIMEOUT_MS = 55_000

        /** Growth that counts: a tile refilling toward its resume gate. */
        private const val GROWTH_MS = 500L
    }
}
