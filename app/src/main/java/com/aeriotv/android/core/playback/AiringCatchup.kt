package com.aeriotv.android.core.playback

/**
 * "Watch from Start" on a program that is still on. Its archive is being written while it plays,
 * so there is nothing past the live moment to seek to, and a provider may answer with only what
 * is there already: that stream ends in the middle of the program, and asking again from the same
 * place gets the part written since. Others send the whole length at once; then none of this acts.
 *
 * A program that was over before it was opened is left alone: it plays, seeks and ends as
 * catch-up always did.
 */
object AiringCatchup {
    /** Archives run behind live by about this much. A guess, not measured on a provider. */
    const val EDGE_MS = 60_000L

    /** A program that has only just begun is as good as live. */
    const val MIN_AIRED_MS = 2 * 60_000L

    private var onAir: String? = null

    fun offered(startMs: Long, endMs: Long, nowMs: Long): Boolean =
        nowMs < endMs && nowMs - startMs >= MIN_AIRED_MS

    /** Whether [key] was being watched while it was on, also once it is over. A player asks every
     *  second; kept here because a mini player and its way back are different screens. */
    @Synchronized
    fun watchedWhileOn(key: String, endMs: Long, nowMs: Long): Boolean {
        if (nowMs < endMs) onAir = key
        return onAir == key
    }

    /** The furthest place a seek may go. Where the viewer is, at [positionMs], is always allowed. */
    fun seekLimit(positionMs: Long, startMs: Long, endMs: Long, nowMs: Long): Long {
        val end = (endMs - startMs - 5_000L).coerceAtLeast(0L)
        return if (nowMs < endMs) minOf(end, maxOf(nowMs - startMs - EDGE_MS, positionMs, 0L)) else end
    }

    /**
     * Where a seek to [targetMs] goes, or null when it asks for more than there is and the viewer at
     * [positionMs] is already at the limit: skipping forward must not go back or load again.
     */
    fun seekTarget(targetMs: Long, positionMs: Long, startMs: Long, endMs: Long, nowMs: Long): Long? {
        val limit = seekLimit(positionMs, startMs, endMs, nowMs)
        if (nowMs < endMs && targetMs > positionMs && limit <= positionMs) return null
        return targetMs.coerceIn(0L, limit)
    }

    enum class Step { LEAVE, WAIT, ASK, GIVE_UP }

    /** Decides, once a second while the stream stands ended, whether to ask for the next part. */
    class Continuation {
        private var lastFrom = Long.MIN_VALUE
        private var lastAskedAt = 0L
        private var emptyTries = 0
        private var gaveUp = false

        /**
         * [positionMs] is where the stream ended. ASK: ask for the program again from there. WAIT:
         * nothing new can be there yet. GIVE_UP comes once, after [MAX_EMPTY_TRIES] tries a minute
         * apart that brought nothing. LEAVE: this is the end.
         */
        fun next(positionMs: Long, startMs: Long, endMs: Long, nowMs: Long): Step {
            val length = endMs - startMs
            if (positionMs >= length - TAIL_MS) return Step.LEAVE
            val empty = lastFrom != Long.MIN_VALUE && positionMs - lastFrom < PROGRESS_MS
            if (!empty) { emptyTries = 0; gaveUp = false }
            if (gaveUp) return Step.LEAVE
            val written = minOf(length, nowMs - startMs - EDGE_MS)
            if (written < minOf(length, positionMs + EDGE_MS)) return Step.WAIT
            if (empty) {
                if (nowMs - lastAskedAt < RETRY_MS) return Step.WAIT
                emptyTries += 1
                if (emptyTries >= MAX_EMPTY_TRIES) { gaveUp = true; return Step.GIVE_UP }
            }
            lastFrom = positionMs
            lastAskedAt = nowMs
            return Step.ASK
        }
    }

    /** This close to the end is the end: a stream rarely runs to the last second. */
    private const val TAIL_MS = 30_000L

    /** An end this close to where the last try began brought nothing new. */
    private const val PROGRESS_MS = 5_000L
    private const val RETRY_MS = 60_000L
    private const val MAX_EMPTY_TRIES = 3
}
