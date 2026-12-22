package com.aeriotv.android.core.playback

import androidx.media3.common.Player

/**
 * Heal for a live raw-TS playhead that is frozen while the player says it is
 * playing and has media buffered.
 *
 * Why this exists. After the first frame, the watchdog's stale reload for
 * raw-TS live needs 25 s of ingest silence AND an empty buffer (under 250 ms
 * ahead). That pair is right for a dead feed, and it was chosen so a quiet
 * upstream is not reopened (a same-channel reopen can trip the server's
 * stream limit). But a player that is READY with playWhenReady set, seconds
 * of media buffered, and a playhead that does not move is not waiting for
 * the network at all: the buffer is full, so the loader stops reading, the
 * buffer never empties, the stale reload never qualifies, and the stall
 * overlay shows "Reconnecting..." for as long as the viewer waits.
 *
 * The rule: frozen for [FROZEN_HEAL_MS] while READY and playWhenReady, not
 * suppressed, with at least [MIN_BUFFER_AHEAD_MS] buffered. First one
 * same-url re-prime; if the playhead is still frozen after that, the
 * holder's player and surface rebuild, whose own budget ends in the
 * unavailable card.
 *
 * What it deliberately does not cover:
 *  - BUFFERING (an underrun or the start gate): the existing rules own that.
 *  - A paused player, a resume gate or audio-only hold (playWhenReady false).
 *  - Playback the platform suppressed (transient audio focus loss during a
 *    call): READY, playWhenReady true, playhead frozen, and perfectly healthy.
 *  - "Video frozen while audio runs": the playhead advances there, and
 *    telling a frozen picture from a still picture needs a frame counter this
 *    rule does not have. Not attempted.
 */
object FrozenPlayheadRule {

    enum class Step {
        NONE,
        /** Re-prime the same url in place. */
        REPRIME,
        /** The re-prime did not move the playhead: rebuild player and surface. */
        REBUILD,
    }

    /**
     * How long the playhead must be frozen before the first heal.
     *
     * UNMEASURED: chosen to be conservative, no device log of this wedge was
     * available when it was written. It is twice the watchdog's 6 s stale
     * threshold, and by then the overlay has been showing "Reconnecting..."
     * for about 11 s. To tune
     * it, count "[RECOVER] playhead frozen" lines in device logs: one that is
     * followed by playback resuming a second or two later WITHOUT the heal's
     * reload having completed means it fired on something that would have
     * recovered alone, and the value is too short.
     */
    const val FROZEN_HEAL_MS = 12_000L

    /** Media that must be buffered ahead for the freeze to be the player's
     *  and not the network's. The holder's own "starving" line uses the same
     *  1.5 s ([AerioExoPlayerHolder.STALL_BUFFER_AHEAD_MS]). */
    const val MIN_BUFFER_AHEAD_MS = 1_500L

    /** A playhead that is moving this long after the last heal means the
     *  heal worked, and the next freeze starts the ladder over. Long enough
     *  that a re-primed stream which plays a moment and wedges again does
     *  not reset it. Unmeasured, like [FROZEN_HEAL_MS]. */
    const val HEALED_AFTER_MS = 30_000L

    /**
     * @param nowMs elapsed-realtime clock of this sample.
     * @param playbackState the player's state.
     * @param playWhenReady the player's playWhenReady.
     * @param suppressed the platform is suppressing playback
     *  (playbackSuppressionReason is not NONE).
     * @param playheadAdvanced the playhead moved since the previous sample.
     * @param lastAdvanceAtMs when the playhead last moved.
     * @param runningSinceMs when playback last became commanded to run
     *  (playWhenReady and READY), or 0 while it is not. Same clock the stall
     *  overlay uses, so a fresh READY never reads as frozen.
     * @param bufferAheadMs bufferedPosition minus currentPosition.
     * @param healsSpent heals this rule already ran since the playhead last
     *  moved for real (see [healed]).
     */
    fun decide(
        nowMs: Long,
        playbackState: Int,
        playWhenReady: Boolean,
        suppressed: Boolean,
        playheadAdvanced: Boolean,
        lastAdvanceAtMs: Long,
        runningSinceMs: Long,
        bufferAheadMs: Long,
        healsSpent: Int,
        frozenHealMs: Long = FROZEN_HEAL_MS,
        minBufferAheadMs: Long = MIN_BUFFER_AHEAD_MS,
    ): Step {
        if (playbackState != Player.STATE_READY || !playWhenReady || suppressed) return Step.NONE
        if (runningSinceMs <= 0L || playheadAdvanced) return Step.NONE
        if (bufferAheadMs < minBufferAheadMs) return Step.NONE
        if (nowMs - maxOf(lastAdvanceAtMs, runningSinceMs) < frozenHealMs) return Step.NONE
        return if (healsSpent <= 0) Step.REPRIME else Step.REBUILD
    }

    /** True when the heal ladder may start over: the playhead is moving while
     *  playback runs, [HEALED_AFTER_MS] or more after the last heal. */
    fun healed(
        playheadAdvanced: Boolean,
        running: Boolean,
        nowMs: Long,
        lastHealAtMs: Long,
        healedAfterMs: Long = HEALED_AFTER_MS,
    ): Boolean = playheadAdvanced && running && nowMs - lastHealAtMs >= healedAfterMs
}
