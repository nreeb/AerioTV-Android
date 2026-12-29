package com.aeriotv.android.core.playback

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/** Background work that gives way to playback. */
object PlaybackYield {
    /** Short, so a channel being opened is not kept waiting for its share of the TV. */
    const val POLL_MS = 500L

    /** Runs [work], or stops it and returns null once [mustStop] is true. */
    suspend fun <T : Any> unlessStopped(mustStop: () -> Boolean, work: suspend () -> T): T? = coroutineScope {
        if (mustStop()) return@coroutineScope null
        var stopped = false
        val job = async { runCatching { work() } }
        val watcher = launch {
            while (!mustStop()) delay(POLL_MS)
            stopped = true
            job.cancel()
        }
        try {
            job.await().getOrElse { if (stopped && it is CancellationException) null else throw it }
        } catch (e: CancellationException) {
            ensureActive()
            if (!stopped) throw e
            null
        } finally {
            watcher.cancel()
        }
    }

    /**
     * Runs [work] once [mustWait] is false. Work stopped by playback starts over after the next
     * wait, so it must leave nothing half done. [onHold] is told whether running work was stopped.
     */
    suspend fun <T : Any> whenFree(
        mustWait: () -> Boolean,
        onHold: (stopped: Boolean) -> Unit = {},
        work: suspend () -> T,
    ): T {
        var stopped = false
        while (true) {
            if (stopped || mustWait()) {
                onHold(stopped)
                while (mustWait()) delay(POLL_MS)
            }
            unlessStopped(mustWait, work)?.let { return it }
            stopped = true
        }
    }
}
