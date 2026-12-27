package com.aeriotv.android.core.playback

import java.io.InputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeoutOrNull

/** One short extra connection to a live channel, to learn whether it has video (see [CutOffReconnect]). */
internal object SecondConnection {
    /** More than the few packets a server sends to keep a connection open. */
    const val ENOUGH_BYTES = LiveNoProgressPolicy.MIN_FLOWING_BYTES

    /** Includes up to 3 s that LiveConnectionRegistry holds a second open to the same channel. */
    const val ASK_FOR_MS = 8_000L

    /**
     * True when the stream from [open] delivers [ENOUGH_BYTES] within [askForMs]. [hangUp] always runs and must
     * close the connection from this thread: a read that waits for the server hears neither a cancelled job nor
     * a timeout.
     */
    suspend fun hasVideo(
        scope: CoroutineScope,
        askForMs: Long = ASK_FOR_MS,
        hangUp: () -> Unit,
        open: () -> InputStream,
    ): Boolean {
        val answer = scope.async(Dispatchers.IO) { delivers(open) }
        return try {
            withTimeoutOrNull(askForMs) { answer.await() } ?: false
        } finally {
            hangUp()
        }
    }

    /** Refused, ended, or hung up on: all of them mean no video here. */
    private fun delivers(open: () -> InputStream): Boolean = try {
        open().use { stream ->
            val buffer = ByteArray(16 * 1024)
            var total = 0L
            while (total < ENOUGH_BYTES) {
                val n = stream.read(buffer)
                if (n < 0) break
                total += n
            }
            total >= ENOUGH_BYTES
        }
    } catch (_: Exception) {
        false
    }
}
