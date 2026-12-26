package com.aeriotv.android.core.playback

import androidx.media3.common.Player

/**
 * Heal for a live raw-TS channel that has sound, bytes and media buffered, but
 * never shows a first picture, and whose player has gone back to BUFFERING.
 *
 * Why this exists. Android TV emulator (API 34), 2026-12-25, a feed with good
 * sound and only damaged video frames:
 *   19:22:36.217 READY
 *   19:22:41.110 BUFFERING
 *   19:22:41.982 "[STALL] playback stalled: state=2 ... buffered ahead 5311ms,
 *                 ingest quiet 0ms", and nothing after it.
 * Media3 calls a video renderer ready for its 5 s joining time only. With no
 * frame by then the player drops to BUFFERING and waits for one forever. Every
 * net in [AerioExoPlayerHolder]'s watchdog stood aside:
 *  - the black-screen net needs the player to be playing for 5 s, the same 5 s;
 *  - the cold-start nets need a tune that never reached READY;
 *  - the stale reload needs silence and an empty buffer.
 * The viewer kept "Reconnecting..." over black, 4 of 4 runs of up to 180 s.
 *
 * The rule: one same-url reload, then the unavailable card with its usual
 * countdown, like every other recovery in the holder. A feed that is repaired
 * at its source comes back by itself that way.
 *
 * After the reload the player often never says READY again, and to the
 * holder the tune then looks like one that never started. Its no-progress net
 * rebuilds the player after 15 s, twice, and shows no card for as long as bytes
 * flow inside its 50 s ceiling. Leaving the tune to it did not work on the same
 * emulator, 2026-12-26: "Buffering..." for the rest of 150 s in 2 of 3 runs,
 * and a rebuilt player without a surface, all black, in the third. So a spent
 * reload counts like steady playback here, and the card comes first, 12 s after
 * the reload. [decide]'s `rebuilt` covers a rebuild that ran all the same.
 *
 * What it leaves alone: a tune that has shown a picture, a buffer that is
 * still low (the network's problem), a running stream switch (the new source
 * may still be connecting), a player without a visible surface, and a channel
 * with no video or with video turned off.
 */
object NoFirstFrameStallRule {

    enum class Step { NONE, RELOAD, UNAVAILABLE }

    /**
     * How long the player must have waited. Longer than the 10 s that
     * the largest learned start gate takes to fill at the speed of the
     * stream, so a deliberate refill is over first. By now the viewer has
     * been without a picture for about 17 s.
     */
    const val STUCK_MS = 12_000L

    /** Media that must be ahead for the wait to be the decoder's and not the
     *  network's: the holder's own "starving" line. */
    const val MIN_BUFFER_AHEAD_MS = AerioExoPlayerHolder.STALL_BUFFER_AHEAD_MS

    /**
     * When the player began to wait with enough media to show a picture, or 0
     * while it does not. The time before the media came is the server's: one
     * that needs 20 to 40 s to find a working stream would otherwise have used
     * up the whole wait when its first bytes arrive.
     */
    fun waitingSinceMs(
        sinceMs: Long,
        nowMs: Long,
        playbackState: Int,
        playWhenReady: Boolean,
        bufferAheadMs: Long,
    ): Long = when {
        // A pause does not count as waiting for a picture.
        playbackState != Player.STATE_BUFFERING || !playWhenReady -> 0L
        bufferAheadMs < MIN_BUFFER_AHEAD_MS -> 0L
        sinceMs != 0L -> sinceMs
        else -> nowMs
    }

    /**
     * How long this opening of the channel has waited: since the player began to
     * wait ([bufferingSinceMs], from [waitingSinceMs]), a surface arrived or
     * the channel was opened, whichever came last. A reload keeps the player
     * in BUFFERING, so without the opening the old wait went on counting: the
     * card came 1.1 s after the reload (same emulator, 2026-12-26).
     */
    fun stuckMs(nowMs: Long, bufferingSinceMs: Long, surfaceSinceMs: Long, openedAtMs: Long): Long =
        if (bufferingSinceMs == 0L) 0L else nowMs - maxOf(bufferingSinceMs, surfaceSinceMs, openedAtMs)

    /**
     * @param reachedSteadyPlayback the tune has been READY and playing.
     * @param firstFrameRendered a picture (or, on radio, sound) was shown.
     * @param videoExpected a video format is known and video is not turned off.
     * @param surfaceVisible there is a surface to paint on.
     * @param switching a stream switch is still settling.
     * @param stuckMs see [stuckMs].
     * @param bufferAheadMs bufferedPosition minus currentPosition.
     * @param reloadSpent the one reload already ran on this tune.
     * @param rebuilt the no-progress net rebuilt the player on this channel, and
     *  no picture came since. Stands in for both the reload and steady playback.
     */
    fun decide(
        playbackState: Int,
        playWhenReady: Boolean,
        reachedSteadyPlayback: Boolean,
        firstFrameRendered: Boolean,
        videoExpected: Boolean,
        surfaceVisible: Boolean,
        switching: Boolean,
        stuckMs: Long,
        bufferAheadMs: Long,
        reloadSpent: Boolean,
        rebuilt: Boolean,
    ): Step {
        if (playbackState != Player.STATE_BUFFERING || !playWhenReady) return Step.NONE
        if ((!reachedSteadyPlayback && !reloadSpent && !rebuilt) || firstFrameRendered) return Step.NONE
        if (!videoExpected || !surfaceVisible || switching) return Step.NONE
        if (bufferAheadMs < MIN_BUFFER_AHEAD_MS || stuckMs < STUCK_MS) return Step.NONE
        return if (reloadSpent || rebuilt) Step.UNAVAILABLE else Step.RELOAD
    }
}
