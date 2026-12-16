package com.aeriotv.android.core.playback

/**
 * Pure rules for telling a BURSTY live feed from a STARVED one, and for building
 * a cushion on a bursty feed before it ever stalls.
 *
 * Measured 2026-12-15 on the Chromecast HD (ESPN+ hockey through Dispatcharr):
 * the feed was silent for 4 to 10 s at a time but kept up with real time over
 * 21 minutes. All four stalls skipped the resume hold with "feed below real
 * time" (media ratio 0.67 to 0.80), because the 30 s ratio window contained the
 * very silence that caused the stall: a 9 s gap in 30 s reads as 0.7 on a feed
 * that is delivering exactly real time. The long ratio below spans minutes and
 * ends at the last delivery, so a gap does not count against the feed.
 */
object LiveCushionPolicy {

    /** Span of the long media-progress ring. */
    const val LONG_WINDOW_MS = 120_000L

    /** The long ring has to cover this much wall clock before its ratio counts. */
    const val LONG_MIN_SPAN_MS = 45_000L

    /** Feed media time per wall second at or above which the feed keeps up. */
    const val KEEPING_UP_MIN = 0.9

    /**
     * Media gained per wall second over the trailing [LONG_WINDOW_MS], measured
     * up to the LAST delivery (the newest sample whose media position moved), or
     * null while the ring spans under [LONG_MIN_SPAN_MS]. [samples] are
     * (wallMs, bufferedPositionMs), oldest first.
     */
    fun longRatio(samples: List<Pair<Long, Long>>): Double? {
        if (samples.size < 2) return null
        var endIdx = -1
        for (i in samples.size - 1 downTo 1) {
            if (samples[i].second > samples[i - 1].second) {
                endIdx = i
                break
            }
        }
        if (endIdx < 0) return null
        val end = samples[endIdx]
        val start = samples.firstOrNull { end.first - it.first <= LONG_WINDOW_MS } ?: return null
        val span = end.first - start.first
        if (span < LONG_MIN_SPAN_MS) return null
        return ((end.second - start.second).toDouble() / span.toDouble()).coerceIn(0.0, 2.0)
    }

    /**
     * The ratio every starved-or-bursty decision uses. The short window alone
     * mistakes a gap for starvation, so a feed counts as keeping up when EITHER
     * window says so. A genuinely starved feed (the 0.68x Streamer case) is low
     * in both. While the long ring is still filling, the short ratio decides.
     */
    fun effectiveRatio(shortRatio: Double?, longRatio: Double?): Double? = when {
        longRatio == null -> shortRatio
        shortRatio == null -> longRatio
        else -> maxOf(shortRatio, longRatio)
    }

    /** Smallest worst gap worth building a cushion for. */
    const val MIN_GAP_MS = 3_000L

    /** Slowdown used to widen the cushion; pitch is kept, so it is hard to hear. */
    const val SLOW_SPEED = 0.95f

    /** Longest continuous slowdown; past it the cushion is not building, so stop. */
    const val MAX_SLOW_MS = 4L * 60L * 1_000L

    /** Quiet time after a slowdown that hit [MAX_SLOW_MS] without finishing. */
    const val COOLOFF_MS = 3L * 60L * 1_000L

    /** A slowdown runs at least this long before the low-water check can end it. */
    const val MIN_SLOW_MS = 10_000L

    /** Gap size times this, plus [HEADROOM_MS], is the cushion worth having. */
    const val HEADROOM_MS = 2_000L

    fun cushionTargetMs(worstGapMs: Long, capMs: Long, holdableMs: Long): Long {
        val want = (worstGapMs * 3L / 2L + HEADROOM_MS).coerceAtMost(capMs)
        return if (holdableMs > 0L) minOf(want, holdableMs) else want
    }

    enum class Action { START, STOP, NONE }

    /**
     * What to do this tick. [aheadLowMs] is the LOWEST buffered-ahead over the
     * last few seconds, not the instantaneous value: a burst briefly lifts the
     * instant value and would otherwise flip the speed back and forth.
     * [slowedForMs] is 0 when not slowing. [coolOffUntilMs] / [nowMs] are on the
     * same clock.
     */
    fun decide(
        slowing: Boolean,
        slowedForMs: Long,
        aheadLowMs: Long,
        worstGapMs: Long,
        ratio: Double?,
        targetMs: Long,
        nowMs: Long,
        coolOffUntilMs: Long,
    ): Action {
        if (slowing) {
            return when {
                // The feed fell behind real time: a slowdown cannot build a cushion on it.
                ratio != null && ratio < KEEPING_UP_MIN -> Action.STOP
                slowedForMs >= MAX_SLOW_MS -> Action.STOP
                slowedForMs >= MIN_SLOW_MS && aheadLowMs >= targetMs -> Action.STOP
                else -> Action.NONE
            }
        }
        if (nowMs < coolOffUntilMs) return Action.NONE
        // Only on proof the feed keeps up; an unmeasured feed is left alone.
        if (ratio == null || ratio < KEEPING_UP_MIN) return Action.NONE
        if (worstGapMs < MIN_GAP_MS) return Action.NONE
        if (targetMs <= 0L || aheadLowMs >= targetMs) return Action.NONE
        return Action.START
    }
}
