package com.aeriotv.android.core.playback

import android.net.Uri
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import kotlin.concurrent.thread
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A local server that is silent on the old session, as on 2026-12-21, through the real HTTP source. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = android.app.Application::class)
class VodSessionRenewalTest {
    private lateinit var server: ServerSocket
    private val sockets = mutableListOf<Socket>()
    private val asked = mutableListOf<String>()
    /** Session ID to status; 0 never answers. */
    @Volatile private var answers: Map<String, Int> = emptyMap()

    private val guard = VodStallGuard(quickMs = 300, patientMs = 600)
    private val old = "vod_1_1"
    private val new = "vod_2_2"
    private val renewal = VodSessionRenewal(guard.deadSpot, newId = { new }, log = {})

    @Before fun setUp() {
        server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = runCatching { server.accept() }.getOrNull() ?: break
                synchronized(sockets) { sockets += socket }
                thread(isDaemon = true) { runCatching { serve(socket) } }
            }
        }
    }

    @After fun tearDown() {
        server.close()
        synchronized(sockets) { sockets.forEach { runCatching { it.close() } } }
    }

    private fun serve(socket: Socket) {
        val reader = socket.getInputStream().bufferedReader()
        while (true) {
            val head = generateSequence(reader::readLine).takeWhile { it.isNotEmpty() }.toList()
            if (head.isEmpty()) return
            val session = head.first().split(' ')[1].substringAfterLast('/').substringBefore('?')
            synchronized(asked) { asked += session }
            val status = answers.getValue(session)
            if (status == 0) return
            val body = if (status == 206) "0123456789" else ""
            socket.getOutputStream().apply {
                write("HTTP/1.1 $status X\r\nContent-Length: ${body.length}\r\n\r\n$body".toByteArray())
                flush()
            }
        }
    }

    private val source by lazy {
        renewal.wrap(
            PlaybackHttp.factory(emptyMap(), "test", connectTimeoutMs = 600, readTimeoutMs = 600),
        ).createDataSource()
    }

    private fun open(): Long = source.open(
        DataSpec.Builder()
            .setUri(Uri.parse("http://127.0.0.1:${server.localPort}/proxy/vod/episode/u-u/$old?m3u_account_id=3"))
            .setPosition(1_000).build(),
    ).also { source.close() }

    private fun openSilently() {
        assertThrows(IOException::class.java) { open() }
        source.close()
    }

    private fun askedSessions() = synchronized(asked) { asked.toList() }

    @Test fun thirdTryUsesANewSessionAndStaysOnIt() {
        answers = mapOf(old to 0, new to 206)
        openSilently()
        openSilently()
        assertEquals(10L, open())
        assertEquals(10L, open())
        assertEquals(listOf(old, old, new, new), askedSessions())
    }

    @Test fun aRefusedNewSessionFallsBackToTheOldOneUnseen() {
        answers = mapOf(old to 0, new to 429)
        openSilently()
        openSilently()
        answers = mapOf(old to 206, new to 429)
        assertEquals(10L, open())
        assertEquals(listOf(old, old, new, old), askedSessions())
    }

    @Test fun anHttpErrorIsNotADeadSpot() {
        answers = mapOf(old to 503)
        repeat(3) { assertThrows(HttpDataSource.InvalidResponseCodeException::class.java) { open() } }
        assertFalse(guard.deadSpot.isStuck())
        assertEquals(listOf(old, old, old), askedSessions())
    }

    @Test fun onlyDispatcharrSessionAddressesAreRenewed() {
        assertEquals(
            "http://h/proxy/vod/movie/u/$new?a=1",
            VodSessionRenewal.renewed("http://h/proxy/vod/movie/u/vod_17_99?a=1", new),
        )
        assertNull(VodSessionRenewal.renewed("http://h/proxy/vod/movie/u", new))
        assertNull(VodSessionRenewal.renewed("http://h/movie/user/pass/12.mkv", new))
    }

    @Test fun aLostNetworkIsNotServerSilence() {
        assertTrue(VodSessionRenewal.isServerSilence(IOException(SocketTimeoutException("timeout"))))
        assertFalse(VodSessionRenewal.isServerSilence(IOException(SocketTimeoutException("failed to connect to /1.2.3.4"))))
        assertFalse(VodSessionRenewal.isServerSilence(IOException("reset")))
    }
}
