package com.aeriotv.android.feature.ondemand

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * When reading the whole library again yields to playback.
 *
 * The read walks every title. On a Sony TV with 127,000 movies it took 50 s beside a channel that
 * had just been opened (2026-12-28), while the player stalled 7 times. So it waits while anything
 * plays, and is stopped when playback starts, unless a screen that lists the library is open:
 * then someone is waiting for it.
 */
internal object LibraryBuildHold {
    /** Short, so a channel being opened is not kept waiting for its share of the TV. */
    const val POLL_MS = 500L

    /** Passing over a tab opens its page; only staying on it asks for the list. */
    const val VISIT_MS = 2_000L

    /** [shownForMs]: how long a library page has been on screen, or null when none is. */
    fun mustWait(playing: Boolean, shownForMs: Long?, pickerOpen: Boolean): Boolean =
        playing && !pickerOpen && (shownForMs == null || shownForMs < VISIT_MS)

    /**
     * Runs [build] when [mustWait] allows it. If that changes while it runs, it is cancelled and
     * starts over after the next wait. [onHold] is told whether a running build was stopped.
     */
    suspend fun <T> run(mustWait: () -> Boolean, onHold: (stopped: Boolean) -> Unit = {}, build: suspend () -> T): T {
        var stopped = false
        while (true) {
            if (stopped || mustWait()) {
                onHold(stopped)
                while (mustWait()) delay(POLL_MS)
            }
            stopped = false
            coroutineScope {
                val work = async { build() }
                val watcher = launch {
                    while (!mustWait()) delay(POLL_MS)
                    stopped = true
                    work.cancel()
                }
                try {
                    Result.success(work.await())
                } catch (e: CancellationException) {
                    ensureActive()
                    if (!stopped) throw e
                    null
                } finally {
                    watcher.cancel()
                }
            }?.let { return it.getOrThrow() }
        }
    }
}
