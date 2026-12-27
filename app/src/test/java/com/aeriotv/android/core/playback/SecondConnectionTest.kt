package com.aeriotv.android.core.playback

import java.io.IOException
import java.io.InputStream
import java.util.concurrent.CountDownLatch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecondConnectionTest {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var hungUp = 0

    private fun ask(askForMs: Long = 5_000, open: () -> InputStream) = runBlocking {
        SecondConnection.hasVideo(scope, askForMs, { hungUp += 1 }, open)
    }

    @Test fun videoIsAYesAndTheConnectionIsClosed() {
        assertTrue(ask { ByteArray(SecondConnection.ENOUGH_BYTES.toInt()).inputStream() })
        assertEquals(1, hungUp)
    }

    @Test fun aFewPacketsAndThenTheEndIsANo() = assertFalse(ask { ByteArray(188 * 5).inputStream() })

    @Test fun aRefusalIsANo() {
        assertFalse(ask { throw IOException("503") })
        assertEquals(1, hungUp)
    }

    @Test fun aSilentServerIsHungUpOnWhenTheTimeIsOver() {
        val closed = CountDownLatch(1)
        val silent = object : InputStream() {
            override fun read(): Int { closed.await(); throw IOException("closed") }
        }
        val answer = runBlocking {
            SecondConnection.hasVideo(scope, 100, { hungUp += 1; closed.countDown() }) { silent }
        }
        assertFalse(answer)
        assertEquals(1, hungUp)
    }
}
