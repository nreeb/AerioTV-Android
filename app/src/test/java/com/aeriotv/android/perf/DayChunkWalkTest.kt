package com.aeriotv.android.perf

import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The background day-chunk walk (`extendGridWindowInBackground`, Dispatcharr >= 0.30): after the
 * live -1h..+24h grid paints, one grid request per missing UTC day is fetched and merged, 250 ms
 * apart, and recorded in `epg_chunk_coverage` so the next launch fetches only what is missing.
 */
@RunWith(RobolectricTestRunner::class)
class DayChunkWalkTest {
    private val day = 86_400_000L

    private fun playlist(url: String, guideDays: Int?) = PlaylistEntity(
        name = "d", urlString = url, sourceType = "DispatcharrApiKey", apiKey = "test-key",
        dispatcharrServerVersion = "0.34.1",
        epgRetentionDays = guideDays ?: com.aeriotv.android.core.data.db.entity.GUIDE_DAYS_ALL,
    )

    /** Wait until the walk has been quiet (no new grid request) for [quietMs]. */
    private suspend fun awaitQuiet(server: FakeDispatcharrServer, quietMs: Long = 1_500, maxMs: Long = 120_000) {
        val t0 = System.currentTimeMillis()
        var last = -1
        var lastChange = System.currentTimeMillis()
        while (System.currentTimeMillis() - t0 < maxMs) {
            val n = server.requestLog.size
            if (n != last) { last = n; lastChange = System.currentTimeMillis() }
            if (System.currentTimeMillis() - lastChange > quietMs && n > 0) return
            delay(100)
        }
    }

    private fun chunkRequests(server: FakeDispatcharrServer) =
        server.requestLog.filter { it.startsWith("/api/epg/grid/?") && "start=" in it }

    /** Fixed Guide Days: a launch fetches each missing day once; the next launch fetches none. */
    @Test
    fun secondWalkFetchesNothingWhenCoverageIsFresh() = runBlocking {
        val now = System.currentTimeMillis()
        val handler = DispatcharrFixtures.epgGridWindowHandler(200, now - 3 * day, now + 6 * day, now)
        FakeDispatcharrServer(emptyMap(), dynamicRoutes = mapOf("/api/epg/grid/" to handler)).use { server ->
            RefreshHarness().use { h ->
                val pl = playlist(server.baseUrl, 2)
                h.db.playlistDao().upsert(pl)
                h.repository.loadEpg(pl).getOrThrow()
                awaitQuiet(server)
                val first = chunkRequests(server).size
                assertTrue("first walk fetched $first chunks: ${server.requestLog}", first in 3..5)
                assertEquals("each day chunk fetched once", first, chunkRequests(server).toSet().size)
                val rowsAfterFirst = h.db.epgProgrammeDao().let { dao ->
                    h.db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM epg_programme").use { c -> c.moveToFirst(); c.getInt(0) }
                }
                assertTrue(rowsAfterFirst > 200 * 24)

                h.repository.loadEpg(pl).getOrThrow() // second launch, coverage is fresh
                awaitQuiet(server)
                assertEquals("second launch refetched chunks", first, chunkRequests(server).size)
            }
        }
    }
}
