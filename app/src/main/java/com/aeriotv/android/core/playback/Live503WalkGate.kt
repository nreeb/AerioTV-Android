package com.aeriotv.android.core.playback

/**
 * Who owns recovery while a Dispatcharr 503 failover walk step is running on
 * the live holder: the walk, or the generic reload ladder.
 *
 * Why this exists. A 503 that is not "Channel is stopping" starts the member
 * stream walk ([LiveStreamFailover.onServer503]). The generic error path used
 * to keep running behind it: it re-opened the same url at once, the server
 * answered 503 again, the second reload was refused by its cooldown, the
 * unavailable card went up and its stop cancelled the walk. The walk needs a
 * stream list, a status read and a change_stream POST, so it almost never got
 * to switch before it was cancelled, and a channel with a working backup
 * stream showed Channel Unavailable.
 *
 * The rule (the same shape a Multiview tile already uses, see
 * [TileLive503Policy] and the tile's walk outcome handler):
 *  - While a 503 walk step is pending for the url that failed, the generic
 *    ladder stands down.
 *  - The walk's outcome decides what happens next. Switched: re-open the same
 *    url, the server now serves another stream behind it. No switch possible:
 *    the generic ladder runs after all, so the unavailable card is still
 *    reached. Exhausted: the walk already raised the card.
 *    A step that ended before it could try (bytes had already arrived on
 *    this tune, the server session is gone) counts as no switch possible.
 *  - A walk that never reports (its requests hang) is bounded by
 *    [WALK_TIMEOUT_MS]; then the generic ladder runs.
 *
 * A tune that cannot walk (not a Dispatcharr admin account, one stream, a
 * pinned feed) never begins here, so its path is unchanged.
 *
 * Pure state, no clock and no coroutines: the holder owns the timer. Main
 * thread only.
 */
class Live503WalkGate(private val timeoutMs: Long = WALK_TIMEOUT_MS) {

    enum class Next {
        /** Nothing to do: not this walk's business, or someone else acts. */
        NOTHING,
        /** The server switched streams: open the same url again. */
        REPRIME_SAME_URL,
        /** Run the generic ladder now (reload, else the unavailable card). */
        GENERIC_LADDER,
    }

    private var url: String? = null
    private var startedAtMs = 0L
    private var errorStoodDown = false

    /** A walk step is pending for [url] and is still inside its time bound. */
    fun isPending(url: String?, nowMs: Long): Boolean =
        this.url != null && this.url == url && nowMs - startedAtMs < timeoutMs

    /** A 503 for [url] was handed to the walk. A second 503 for the same url
     *  while the step is pending does not restart the time bound. */
    fun begin(url: String, nowMs: Long) {
        if (this.url == url) return
        this.url = url
        startedAtMs = nowMs
        errorStoodDown = false
    }

    /** The terminal player error for the pending 503 arrived and was told to
     *  stand down: the player is idle and only this gate will restart it. */
    fun noteErrorStoodDown() {
        if (url != null) errorStoodDown = true
    }

    /**
     * The walk step for the 503 ended with [outcome]; [urlNow] is the url the
     * holder is on now. Always ends the pending state.
     */
    fun onOutcome(outcome: LiveStreamFailover.WalkOutcome, urlNow: String?): Next {
        val mine = url != null && url == urlNow
        val stoodDown = errorStoodDown
        clear()
        if (!mine) return Next.NOTHING
        return when (outcome) {
            LiveStreamFailover.WalkOutcome.SWITCHED -> Next.REPRIME_SAME_URL
            // The walk's own exhausted hook already raised the card.
            LiveStreamFailover.WalkOutcome.EXHAUSTED -> Next.NOTHING
            // The terminal error is still on its way when it has not stood
            // down yet: it finds nothing pending and runs the ladder itself.
            // Aborted is the same for the gate: the step will not switch
            // (a 503 in the middle of playback, a session that is gone), so
            // the ladder runs at once instead of after the time bound.
            LiveStreamFailover.WalkOutcome.NO_SWITCH,
            LiveStreamFailover.WalkOutcome.ABORTED ->
                if (stoodDown) Next.GENERIC_LADDER else Next.NOTHING
        }
    }

    /** The time bound ran out. Always ends the pending state. */
    fun onTimeout(urlNow: String?): Next {
        val mine = url != null && url == urlNow
        clear()
        return if (mine) Next.GENERIC_LADDER else Next.NOTHING
    }

    /** New tune, stop or teardown: forget the walk. */
    fun clear() {
        url = null
        startedAtMs = 0L
        errorStoodDown = false
    }

    companion object {
        /**
         * How long one 503 walk step may hold the generic ladder off.
         *
         * UNMEASURED: no device log of a full 503 walk step was available when
         * this was written. A step is a stream list read (cached after the
         * first), a status read capped at 3 s, and one change_stream POST, so
         * 15 s is several times a healthy step and still well under the 28 s
         * first-byte budget. To tune it, count
         * "[FAILOVER] 503 walk step timed out" lines in device logs against
         * "[FAILOVER] 503 walk switched stream" lines: timeouts on a healthy
         * server mean it is too short.
         */
        const val WALK_TIMEOUT_MS = 15_000L

        /** Delay before the same url is opened again after the server
         *  switched streams (the tile's value, Apple parity). */
        const val POST_SWITCH_REPRIME_MS = TileLive503Policy.POST_SWITCH_RESTART_MS
    }
}
