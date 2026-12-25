package com.aeriotv.android.core.data.vod

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * Runs a blocking [scan] and calls [onStop] as soon as the caller is cancelled. A check between
 * rows is too late for a database cursor: it reads the whole result before it gives the first row.
 * Call on a dispatcher with a free thread, since [onStop] runs beside the scan.
 */
internal suspend fun <T> stoppable(onStop: () -> Unit, scan: () -> T): T = coroutineScope {
    val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            awaitCancellation()
        } finally {
            onStop()
        }
    }
    try {
        scan()
    } catch (t: Throwable) {
        // A scan stopped this way fails with the database's own error; the caller was cancelled.
        ensureActive()
        throw t
    } finally {
        watcher.cancel()
    }
}
