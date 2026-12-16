package com.aeriotv.android.core.playback

/**
 * Pure rules for telling a BURSTY live feed from a STARVED one.
 *
 * Measured 2026-12-15 on the Chromecast HD (ESPN+ hockey through Dispatcharr):
 * the feed was silent for 4 to 10 s at a time but kept up with real time over
 * 21 minutes. All four stalls skipped the resume hold with "feed below real
 * time" (media ratio 0.67 to 0.80), because the 30 s ratio window contained the
 * very silence that caused the stall: a 9 s gap in 30 s reads as 0.7 on a feed
 * that is delivering exactly real time. The long ratio below spans minutes and
 * ends at the last delivery, so a gap does not count against the feed.
 *
 * Tried and removed the same day: a proactive 0.95x slowdown to build a cushion
 * before the first stall. On that feed it never lifted the buffer's low-water
 * mark (it stayed near 5.8 s of a 12 s target), left the playhead about 35 s
 * behind the wall clock after 17 minutes, and coincided with an audio timestamp
 * discontinuity. The resume hold and the learned start buffer, which this
 * policy now lets run on a bursty feed, are the protection.
 */
object FeedRatePolicy {

    /** Span of the long media-progress ring. */
    const val LONG_WINDOW_MS = 120_000L

    /** The long ring has to cover this much wall clock before its ratio counts. */
    const val LONG_MIN_SPAN_MS = 45_000L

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

    /** Past this much silence right now, the long ratio is ignored. Above the 12 s resume-hold cap's
     *  worst gaps seen on a bursty feed (10 s), below the point a viewer waits on a dead one. */
    const val MAX_SILENCE_FOR_LONG_MS = 15_000L

    /**
     * The ratio every starved-or-bursty decision uses. The short window alone
     * mistakes a gap for starvation, so a feed counts as keeping up when EITHER
     * window says so. A genuinely starved feed (the 0.68x Streamer case) is low
     * in both. While the long ring is still filling, the short ratio decides.
     */
    fun effectiveRatio(shortRatio: Double?, longRatio: Double?, silenceMs: Long): Double? = when {
        // Measured 2026-12-15 on the Chromecast: the provider feed stopped
        // outright and the long ratio, which ends at the last delivery, kept
        // reading 1.02. The resume hold re-armed for 25 s a time and the
        // viewer sat frozen with no reconnect. A silence longer than any burst
        // gap seen (10 s) means the feed is not bursting, it is gone.
        silenceMs > MAX_SILENCE_FOR_LONG_MS -> shortRatio
        longRatio == null -> shortRatio
        shortRatio == null -> longRatio
        else -> maxOf(shortRatio, longRatio)
    }
}
