package com.aeriotv.android.core.playback

/**
 * When to ask, on a second connection, whether a cut-off live channel has video again.
 *
 * A live channel that was playing and lost its stream is opened again at once. When that connection delivers
 * nothing, the no-data net waits 50 s and then shows the unavailable card for 5 s more, although a new
 * connection might have video at once. Sony TV 2026-12-26 20:22: 50.9 s on a connection that sent nothing,
 * the next one had video in under a second. Emulator 2026-12-27: 6 of 6 cut-offs like that kept the picture
 * away for 60 to 92 s.
 *
 * Giving the silent connection up sooner is not safe: a Dispatcharr server can be silent on it for 20 to 40 s
 * while it moves to another source (Issue #17), and a new request would make it begin again. So the silent
 * connection stays open while a second one asks for a few seconds ([SecondConnection]). Only when that one
 * delivers is the channel opened again. If it does not, nothing has changed for the first.
 *
 * Main thread, like the watchdog that reads it. Times are elapsedRealtime.
 */
internal class CutOffReconnect {
    private var primedAtMs = NONE
    private var asked = 0

    /** A connection was opened at [primedAtMs]; [hadPlayed] says whether the channel was playing before it. */
    fun onReconnect(primedAtMs: Long, hadPlayed: Boolean) {
        this.primedAtMs = if (hadPlayed) primedAtMs else NONE
        asked = 0
    }

    /**
     * Whether to ask now. True once for each of [ASK_AT_MS]. A later tune has another [currentPrimeMs], so it
     * can never use what was meant for this one. A single byte ends the asking: the server is there.
     */
    fun shouldAsk(currentPrimeMs: Long, nowMs: Long, feedBytes: Long, waitingForVideo: Boolean, canWalk: Boolean): Boolean {
        if (!isSilent(currentPrimeMs, feedBytes) || !waitingForVideo || canWalk) return false
        if (asked >= ASK_AT_MS.size || nowMs - currentPrimeMs < ASK_AT_MS[asked]) return false
        asked += 1
        return true
    }

    /** Whether the connection opened at [currentPrimeMs] is the one after the cut-off and has still sent nothing. */
    fun isSilent(currentPrimeMs: Long, feedBytes: Long): Boolean =
        primedAtMs != NONE && primedAtMs == currentPrimeMs && feedBytes == 0L

    companion object {
        private const val NONE = -1L

        /** Silence after which each question is asked. The last one ends before the 50 s of the no-data net. */
        val ASK_AT_MS = longArrayOf(15_000L, 26_000L, 37_000L)
    }
}
