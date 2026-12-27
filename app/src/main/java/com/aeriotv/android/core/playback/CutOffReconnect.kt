package com.aeriotv.android.core.playback

/**
 * How long the first connection after a cut-off may stay silent.
 *
 * A live channel that was playing and lost its stream is opened again at once. When that connection delivers
 * nothing, the no-data net waits 50 s, as for a channel that is only starting, and then shows the unavailable
 * card for 5 s more, although a new connection might have video at once. Sony TV 2026-12-26 20:22: 50.9 s on
 * a connection that sent nothing, the next one had video in under a second. Emulator 2026-12-27: 6 of 6
 * cut-offs like that kept the picture away for 60 to 92 s.
 *
 * So that one connection is given up after [waitMs] and opened again in place, once for each cut-off. The
 * connection after it has the full wait again, so a server that needs longer is not asked over and over.
 *
 * Asking on a second connection while the first stays open was tried and removed: on an account with a stream
 * limit the server ends its oldest connection for it, which is the silent one or another TV's.
 *
 * Main thread, like the watchdog that reads it. Times are elapsedRealtime.
 */
internal class CutOffReconnect {
    private var primedAtMs = NONE

    /** A connection was opened at [primedAtMs]; [hadPlayed] says whether the channel was playing before it. */
    fun onReconnect(primedAtMs: Long, hadPlayed: Boolean) {
        this.primedAtMs = if (hadPlayed) primedAtMs else NONE
    }

    /**
     * Whether the connection opened at [currentPrimeMs] should be given up now. A later tune has another prime
     * time, so it can never use what was meant for this one. A single byte ends the short wait: the server is
     * there. A tune that can walk is left alone, because the walk needs its connection.
     */
    fun isDue(
        currentPrimeMs: Long,
        nowMs: Long,
        feedBytes: Long,
        waitMs: Long,
        waitingForVideo: Boolean,
        canWalk: Boolean,
    ): Boolean = primedAtMs != NONE && primedAtMs == currentPrimeMs && feedBytes == 0L &&
        waitingForVideo && !canWalk && nowMs - currentPrimeMs >= waitMs

    companion object {
        private const val NONE = -1L

        /** Dispatcharr can be silent for 20 to 40 s on the open connection while it moves to another source
         *  (Issue #17). A new request before that would make it start over. */
        const val DISPATCHARR_WAIT_MS = 42_000L

        /** The channel's silent-start budget, and never less than [DISPATCHARR_WAIT_MS] on a Dispatcharr stream. */
        fun waitMs(url: String, learnedFirstByteMs: Int?): Long {
            val budget = LiveStreamFailover.firstTuneBudgetMs(learnedFirstByteMs)
            return if (url.contains("/proxy/ts/", ignoreCase = true)) maxOf(budget, DISPATCHARR_WAIT_MS) else budget
        }
    }
}
