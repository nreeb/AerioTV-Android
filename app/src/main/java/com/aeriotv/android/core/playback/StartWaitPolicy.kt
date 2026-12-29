package com.aeriotv.android.core.playback

import com.aeriotv.android.core.preferences.LearnedStartBuffer

/**
 * Whether a channel starts at once or waits until more is buffered.
 *
 * Every channel starts at once and fills its buffer while it plays. Only one that stalled in
 * [SLOW_PLAYS] plays in a row waits, for as long as its worst silence: a feed that is always
 * uneven is remembered, and one bad moment of the TV, the server or the app is not held against
 * the channel (fork owner, 2026-12-28). After [TRY_AGAIN_MS] it starts at once again; if that play
 * stalls too, the wait is back at once.
 */
object StartWaitPolicy {
    const val SLOW_PLAYS = 3
    const val TRY_AGAIN_MS = 24L * 60L * 60L * 1_000L

    /** This long without a stall is a good play, and the count starts over. */
    const val GOOD_PLAY_MS = 5L * 60L * 1_000L

    /** A silence this short is covered by the normal start already: not the feed's doing. */
    const val COVERED_MS = 1_200

    private const val HEADROOM_MS = 1_000L

    /** How much to buffer before this channel starts, or 0 to start at once. */
    fun waitMs(entry: LearnedStartBuffer?, nowMs: Long): Int =
        if (entry != null && entry.slowPlays >= SLOW_PLAYS && nowMs - entry.learnedAtMs in 0..TRY_AGAIN_MS) entry.ms else 0

    /**
     * What to remember after a stall whose longest silence was [worstGapMs], or null for nothing
     * new. [counted]: this play has counted as a slow one already.
     */
    fun afterStall(
        entry: LearnedStartBuffer?,
        worstGapMs: Long,
        counted: Boolean,
        nowMs: Long,
        maxMs: Int,
    ): LearnedStartBuffer? {
        val measured = (worstGapMs + HEADROOM_MS).coerceAtMost(maxMs.toLong()).toInt()
        if (measured <= COVERED_MS) return null
        if (entry == null || entry.slowPlays == 0) return LearnedStartBuffer(measured, nowMs, slowPlays = 1)
        // The daily retry stalled: the wait returns, as long as this play showed it has to be.
        if (entry.slowPlays >= SLOW_PLAYS && waitMs(entry, nowMs) == 0) return LearnedStartBuffer(measured, nowMs, SLOW_PLAYS)
        val ms = maxOf(entry.ms, measured)
        // The time stays, so a channel that is opened often still gets its daily retry.
        if (entry.slowPlays >= SLOW_PLAYS) return entry.copy(ms = ms)
        return LearnedStartBuffer(ms, nowMs, entry.slowPlays + if (counted) 0 else 1)
    }

    /** What to remember after a good play, or null for nothing new. A play that waited says nothing about starting at once. */
    fun afterGoodPlay(entry: LearnedStartBuffer?, nowMs: Long): LearnedStartBuffer? =
        entry?.takeIf { it.slowPlays > 0 && waitMs(it, nowMs) == 0 }?.copy(slowPlays = 0)
}
