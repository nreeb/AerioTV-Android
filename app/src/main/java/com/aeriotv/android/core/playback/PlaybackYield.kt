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
}
