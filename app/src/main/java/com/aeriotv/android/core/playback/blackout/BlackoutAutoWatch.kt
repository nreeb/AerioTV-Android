package com.aeriotv.android.core.playback.blackout

/**
 * Decides, look by look, when the automatic check tries a channel's other feeds.
 * Pure: the player side grabs the frames and keeps the clock.
 *
 * It cannot tell a blackout notice from any other still picture, so it asks for two
 * things: the picture has to stay the same over several looks, and the walk it starts
 * only accepts a feed whose picture moves ([BlackoutWalker.walk] requireMotion).
 *
 * A notice with a slowly drifting background is not quite still. A slow live shot looks
 * the same for a while, so that needs more looks ([DRIFTING_LOOKS]).
 */
class BlackoutAutoWatch {
    private var coolUntilMs: Long? = null

    /** The picture that has not changed since the first of [looks] looks. */
    private var since: LumaFrame? = null
    private var looks = 0
    private var drifted = false

    /** Another feed started: forget the earlier picture. */
    fun reset() {
        since = null
        looks = 0
        drifted = false
    }

    /** One look, [SAMPLE_INTERVAL_MS] after the last. True when the other feeds should be tried. */
    fun observe(frames: List<LumaFrame>, nowMs: Long): Boolean {
        if (coolUntilMs?.let { nowMs < it } == true || !BlackoutJudge.isNearlyStill(frames)) {
            reset()
            return false
        }
        val first = frames.first()
        if (since?.let { BlackoutJudge.meanAbsDiff(it, first) <= BlackoutJudge.SAME_SLATE_MAX_DIFF } != true) {
            reset()
            since = first
        }
        looks++
        if (!BlackoutJudge.isStill(frames)) drifted = true
        if (looks < if (drifted) DRIFTING_LOOKS else STILL_LOOKS) return false
        reset()
        return true
    }

    /** A walk ended, by itself or from the menu button; [found] = it switched to another feed. */
    fun onWalkDone(found: Boolean, nowMs: Long) {
        reset()
        coolUntilMs = nowMs + if (found) FOUND_COOLDOWN_MS else NONE_FOUND_COOLDOWN_MS
    }

    companion object {
        /** Time between looks. */
        const val SAMPLE_INTERVAL_MS = 10_000L

        /** Looks a still picture has to last: about 20 seconds. */
        const val STILL_LOOKS = 3

        /** Looks a drifting picture has to last: about a minute. */
        const val DRIFTING_LOOKS = 7

        /** After a walk that found a feed: let it play before judging again. */
        const val FOUND_COOLDOWN_MS = 60_000L

        /** After a walk that found nothing better: the program may start on another feed later. */
        const val NONE_FOUND_COOLDOWN_MS = 10L * 60_000L
    }
}
