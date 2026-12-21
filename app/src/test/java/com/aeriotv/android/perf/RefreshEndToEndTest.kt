package com.aeriotv.android.perf

import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The real PlaylistRepository.refresh() against a local fake provider, Room and all: how many
 * requests it makes, that the child-safety filter fails closed, and that it reads gzip.
 */
@RunWith(RobolectricTestRunner::class)
class RefreshEndToEndTest {
    /**
     * Always on, machine-independent: how many requests a direct-connect refresh makes. Pins the
     * current shape (one list fetch per endpoint, whoami twice, the rest optional probes) so an
     * accidental fan-out or a per-page re-fetch shows up as a failing count, not as a slow app.
     */
    @Test
    fun dispatcharrRefreshRequestBudget() = runBlocking {
        val routes = mapOf(
            "/api/channels/channels/" to DispatcharrFixtures.channelsJson(300),
            "/api/channels/groups/" to "[]",
            "/api/epg/epgdata/" to DispatcharrFixtures.epgDataJson(100),
            "/api/epg/sources/" to "[]",
        )
        FakeDispatcharrServer(routes).use { server ->
            RefreshHarness().use { h ->
                val playlist = PlaylistEntity(name = "d", urlString = server.baseUrl, sourceType = "DispatcharrApiKey", apiKey = "test-key")
                h.db.playlistDao().upsert(playlist)
                assertTrue(h.repository.refresh(playlist).isSuccess)
                val r = server.requestsByPath
                for (p in listOf("/api/channels/channels/", "/api/channels/groups/", "/api/epg/epgdata/", "/api/epg/sources/")) {
                    org.junit.Assert.assertEquals("requests to $p", 1, r[p])
                }
                assertTrue("total requests ${r.values.sum()}: $r", r.values.sum() <= 10)
            }
        }
    }

    /**
     * On a server with a real round trip (a VPN, another house) the independent lookups must overlap:
     * one after another, they are the whole refresh. Counted, not timed, so it holds on any machine.
     */
    @Test
    fun dispatcharrLookupsOverlapOnARemoteLink() = runBlocking {
        val routes = mapOf(
            "/api/channels/channels/" to DispatcharrFixtures.channelsJson(100),
            "/api/channels/groups/" to "[]",
            "/api/epg/epgdata/" to DispatcharrFixtures.epgDataJson(100),
            "/api/epg/sources/" to "[]",
        )
        FakeDispatcharrServer(routes, latencyMs = 200).use { server ->
            RefreshHarness().use { h ->
                val playlist = PlaylistEntity(name = "d", urlString = server.baseUrl, sourceType = "DispatcharrApiKey", apiKey = "test-key")
                h.db.playlistDao().upsert(playlist)
                assertTrue(h.repository.refresh(playlist).isSuccess)
                assertTrue("requests ran one at a time", server.peakConcurrent.get() >= 2)
            }
        }
    }

    private fun meJson(profiles: List<Int>) =
        """{"id":1,"username":"kid","api_key":"k","channel_profiles":[${profiles.joinToString(",")}]}"""

    /**
     * Child-safety filter, always on. The account's channel-profile membership is fetched
     * alongside the other lookups now, so pin both outcomes: members only when it answers,
     * NOTHING (a failed refresh, the prior list kept) when it does not. Fail-closed.
     */
    @Test
    fun accountProfileFilterStaysFailClosed() = runBlocking {
        val channels = DispatcharrFixtures.channelsJson(50)
        val base = mapOf(
            "/api/channels/channels/" to channels,
            "/api/channels/groups/" to "[]",
            "/api/epg/epgdata/" to "[]",
            "/api/epg/sources/" to "[]",
            "/api/accounts/users/me/" to meJson(listOf(7)),
        )
        // Membership answers: only channels 64000..64004 survive.
        FakeDispatcharrServer(base + ("/api/channels/profiles/7/" to """{"id":7,"name":"kids","channels":[64000,64001,64002,64003,64004]}""")).use { server ->
            RefreshHarness().use { h ->
                val pl = PlaylistEntity(name = "d", urlString = server.baseUrl, sourceType = "DispatcharrApiKey", apiKey = "test-key")
                h.db.playlistDao().upsert(pl)
                val r = h.repository.refresh(pl)
                org.junit.Assert.assertTrue(r.exceptionOrNull()?.toString(), r.isSuccess)
                org.junit.Assert.assertEquals(5, r.getOrThrow().size)
            }
        }
        // Membership is unavailable: the refresh FAILS, it never widens to all 50 channels.
        FakeDispatcharrServer(base).use { server ->
            RefreshHarness().use { h ->
                val pl = PlaylistEntity(name = "d", urlString = server.baseUrl, sourceType = "DispatcharrApiKey", apiKey = "test-key")
                h.db.playlistDao().upsert(pl)
                val r = h.repository.refresh(pl)
                org.junit.Assert.assertTrue("must fail closed, got ${r.getOrNull()?.size} channels", r.isFailure)
            }
        }
    }

    /**
     * Always on: the client advertises gzip and reads a compressed response. Compression is the
     * server's to switch on (a stock Dispatcharr behind some proxies sends JSON uncompressed);
     * this pins that the app side of the bargain holds, and reports what it is worth.
     */
    @Test
    fun clientNegotiatesGzipAndDecodesIt() = runBlocking {
        val channels = DispatcharrFixtures.channelsJson(7_894)
        val routes = mapOf(
            "/api/channels/channels/" to channels, "/api/channels/groups/" to "[]",
            "/api/epg/epgdata/" to DispatcharrFixtures.epgDataJson(16_746), "/api/epg/sources/" to "[]",
        )
        var plainBytes = 0L; var gzBytes = 0L
        for (gz in listOf(false, true)) {
            FakeDispatcharrServer(routes, gzip = gz).use { server ->
                RefreshHarness().use { h ->
                    val pl = PlaylistEntity(name = "d", urlString = server.baseUrl, sourceType = "DispatcharrApiKey", apiKey = "test-key")
                    h.db.playlistDao().upsert(pl)
                    val r = h.repository.refresh(pl)
                    assertTrue(r.exceptionOrNull()?.toString(), r.isSuccess)
                    org.junit.Assert.assertEquals(7_894, r.getOrThrow().size)
                    assertTrue("Accept-Encoding was ${server.lastAcceptEncoding}", server.lastAcceptEncoding?.contains("gzip") == true)
                    if (gz) gzBytes = server.bytes.get() else plainBytes = server.bytes.get()
                }
            }
        }
        println("GZIP refresh bytes on the wire: uncompressed=$plainBytes gzip=$gzBytes (${gzBytes * 100 / plainBytes}%)")
        assertTrue("gzip $gzBytes vs plain $plainBytes", gzBytes < plainBytes / 2)
    }
}
