package com.aeriotv.android.core.playback

/**
 * When the feed of the current tune began to flow, for [LiveNoProgressPolicy]:
 * the time the server needs to find a working source is not the decoder's.
 *
 * A source can also send a little, die before there was a picture, and be
 * replaced by the server on the same connection; and a last burst of the
 * channel before this one can land after the reset. Either way the old start
 * is followed by a long silence, so the first byte after one starts the clock
 * again. Only once per tune: on a feed that is silent that long every time, a
 * dead decoder would otherwise never be found.
 *
 * Not thread safe; the caller holds its own lock.
 */
class FeedStartClock {
    private var startedAtMs = 0L
    private var restarted = false

    /** A new connection is being opened. */
    fun reset() {
        startedAtMs = 0L
        restarted = false
    }

    /**
     * @param totalBytes bytes of this tune, these included.
     * @param gapMs time without bytes before these.
     */
    fun onBytes(totalBytes: Long, gapMs: Long, nowMs: Long) {
        if (startedAtMs == 0L) {
            if (totalBytes >= LiveNoProgressPolicy.MIN_FLOWING_BYTES) startedAtMs = nowMs
        } else if (!restarted && gapMs > LiveNoProgressPolicy.FLOWING_RECENT_MS) {
            restarted = true
            startedAtMs = nowMs
        }
    }

    /** 0 while the feed has not begun. */
    fun flowingForMs(nowMs: Long): Long = if (startedAtMs == 0L) 0L else nowMs - startedAtMs
}
