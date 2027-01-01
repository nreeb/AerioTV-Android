package com.aeriotv.android.core.playback.blackout

/**
 * What to do when the feed the blackout check picked stops playing.
 *
 * On a normal channel the server moves to another stream after about 15 seconds without
 * data. A feed played directly has no other stream there, and the app's own switching
 * stands down for it ([BlackoutPin]), so a viewer was left with a frozen picture. In a
 * real server's log of 2026-12-31 the server gave up on such a feed 8 times in one
 * evening. Twice the feed was gone with an error and played again within a minute.
 *
 * Pure: the player side says once a second whether the picture moves on.
 */
class PinnedFeedWatch {
    enum class Action { NONE, TRY_OTHERS, BACK_TO_CHANNEL }

    private var stoppedAtMs: Long? = null
    private var triedAtMs: Long? = null

    /** True when the picture on screen is a stopped one and says nothing about the feed. */
    fun standsStill(nowMs: Long): Boolean = stoppedAtMs?.let { nowMs - it >= STANDS_MS } == true

    /** The minute starts again, after the other feeds were looked at. */
    fun restart() {
        stoppedAtMs = null
    }

    /**
     * [playing] = the picture moves on, or is meant to stand still (paused, rewound).
     * [canLook] = pictures can be compared now; not with the screen off.
     */
    fun observe(playing: Boolean, failed: Boolean, nowMs: Long, canLook: Boolean = true): Action {
        if (playing) {
            stoppedAtMs = null
            return Action.NONE
        }
        val stoppedFor = nowMs - (stoppedAtMs ?: nowMs.also { stoppedAtMs = it })
        if (stoppedFor >= LEAVE_AFTER_MS) {
            stoppedAtMs = null
            return Action.BACK_TO_CHANNEL
        }
        if (!canLook || (!failed && stoppedFor < STALL_MS)) return Action.NONE
        if (triedAtMs?.let { nowMs - it < TRY_AGAIN_MS } == true) return Action.NONE
        triedAtMs = nowMs
        return Action.TRY_OTHERS
    }

    companion object {
        /** Longer than a hiccup, for a button press while the feed is stopped. */
        const val STANDS_MS = 3_000L

        /** A picture that stands still this long is a stopped feed, a little more than the server waits. */
        const val STALL_MS = 20_000L

        /** A feed that does not come back in this time is given up. */
        const val LEAVE_AFTER_MS = 60_000L

        /** Between two looks at the other feeds, so a shaky feed is not left every minute. */
        const val TRY_AGAIN_MS = 5L * 60_000L
    }
}
