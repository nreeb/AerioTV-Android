package com.aeriotv.android.core.network

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** What the background refresh relies on: an unchanged playlist is not sent again, a changed one is. */
class UnchangedPlaylistFetchTest {
    @Volatile private var etag = "\"v1\""
    @Volatile private var body = "#EXTM3U\n#EXTINF:-1,One\nhttp://example.com/1.ts\n"
    @Volatile private var sendsTag = true
    private var fullAnswers = 0

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/list.m3u") { ex ->
            if (sendsTag) ex.responseHeaders.add("ETag", etag)
            if (sendsTag && ex.requestHeaders.getFirst("If-None-Match") == etag) {
                ex.sendResponseHeaders(304, -1)
            } else {
                fullAnswers++
                val bytes = body.toByteArray()
                ex.sendResponseHeaders(200, bytes.size.toLong())
                ex.responseBody.write(bytes)
            }
            ex.close()
        }
        start()
    }
    private val url = "http://127.0.0.1:${server.address.port}/list.m3u"
    private val dest = File.createTempFile("unchanged", ".m3u")

    @After fun close() {
        server.stop(0)
        dest.delete()
    }

    private fun fetch(sent: FeedValidators?) = runBlocking { PlaylistFetcher().fetchToFileIfChanged(url, dest, sent) }

    @Test fun unchangedIsNotDownloadedAgain() {
        val first = fetch(null)
        assertNotNull(first)
        assertNull(fetch(first))
        assertNull(fetch(first))
        assertEquals(1, fullAnswers)
    }

    @Test fun changedIsDownloaded() {
        val first = fetch(null)
        etag = "\"v2\""
        body = "#EXTM3U\n#EXTINF:-1,Two\nhttp://example.com/2.ts\n"
        val second = fetch(first)
        assertEquals("\"v2\"", second?.etag)
        assertEquals(body, dest.readText())
        assertEquals(2, fullAnswers)
    }

    @Test fun aServerWithoutTagsIsAlwaysDownloaded() {
        sendsTag = false
        val first = fetch(null)
        fetch(first)
        assertEquals(2, fullAnswers)
    }
}
