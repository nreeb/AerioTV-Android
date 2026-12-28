package com.aeriotv.android.feature.ondemand

/**
 * When reading the whole library again yields to playback.
 *
 * The read walks every title. On a Sony TV with 127,000 movies it took 50 s beside a channel that
 * had just been opened (2026-12-28), while the player stalled 7 times. So it waits while anything
 * plays, unless a screen that lists the library is open: then someone is waiting for it.
 */
internal object LibraryBuildHold {
    /** Short, so opening Movies beside the mini player does not wait noticeably. */
    const val POLL_MS = 500L

    fun mustWait(playing: Boolean, wanted: Boolean): Boolean = playing && !wanted

    /** [onHold] runs once, when the wait starts. */
    suspend fun await(playing: () -> Boolean, wanted: () -> Boolean, sleep: suspend (Long) -> Unit, onHold: () -> Unit = {}) {
        if (!mustWait(playing(), wanted())) return
        onHold()
        while (mustWait(playing(), wanted())) sleep(POLL_MS)
    }
}
