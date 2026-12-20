package com.aeriotv.android.core.media.perf

import com.aeriotv.android.core.media.emby.EmbyParser
import com.aeriotv.android.core.media.server.ServerRef
import androidx.room.withTransaction
import com.aeriotv.android.core.data.db.AerioDatabase
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.MediaServerRepository
import com.aeriotv.android.core.media.MediaServerStore
import com.aeriotv.android.core.media.PlexSetup
import com.aeriotv.android.core.media.ServerKeys
import com.aeriotv.android.core.media.match.MatchTitle
import com.aeriotv.android.core.media.match.TitleMatcher
import com.aeriotv.android.core.media.server.ServerLibrary
import com.aeriotv.android.core.media.server.ServerLibraryType
import com.aeriotv.android.core.media.testing.FakeMediaServerDao
import com.aeriotv.android.core.media.testing.FakeMediaServerDao.Companion.M
import com.aeriotv.android.core.media.testing.FakeSession
import com.aeriotv.android.core.media.testing.MediaTesting
import com.aeriotv.android.perf.Bench
import io.mockk.clearMocks
import io.mockk.clearStaticMockk
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

/**
 * Timing of the media server's heavy paths, held to `perf/baselines/jvm/media-server.json`.
 * Runs with -Pbench (CI runs it on every push); see docs/Performance.md.
 */
class MediaServerBenchmarkTest {
    private fun titles(n: Int, prefix: String, idEvery: Int) = (1..n).map { i ->
        MatchTitle("$prefix$i", if (i % idEvery == 0) null else "t$i", "title $i", 1990 + i % 30)
    }

    /**
     * A library refresh of [n] movies against a playlist holding half of them, through the fakes.
     * The server, mocks and scope are built once; each run gets a fresh database and library, so
     * every run does the full match.
     */
    private fun refresh(n: Int): () -> Unit {
        val db = mockk<AerioDatabase>()
        coEvery { db.withTransaction(any<suspend () -> Any?>()) } coAnswers { secondArg<suspend () -> Any?>().invoke() }
        val session = FakeSession().apply {
            libraries = listOf(ServerLibrary("1", "Movies", ServerLibraryType.MOVIE))
            pages["1"] = (1..n).map { i -> FakeSession.movie("m$i", "Movie $i", 1990 + i % 30, tmdb = if (i % 5 == 0) null else "t$i") }
        }
        val setup = MutableStateFlow<PlexSetup?>(PlexSetup("acct", "n", false, MediaTesting.server(), null))
        val store = mockk<MediaServerStore> { every { plex } returns setup }
        val repository = mockk<MediaServerRepository> {
            every { this@mockk.store } returns store
            MediaTesting.stubSessions(this, setup) { session }
        }
        val catalog = mockk<VodCatalogStore>(relaxed = true)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        return {
            val dao = FakeMediaServerDao().apply {
                (1..n / 2).forEach { i -> playlistTitle("pl", M, "pm$i", "Movie $i", 1990 + i % 30, tmdbId = if (i % 7 == 0) null else "t$i") }
            }
            val lib = MediaServerLibrary(repository, db, dao, catalog, scope, MediaTesting.Clock()) { false }
            runBlocking { lib.refresh("pl") }
            // mockk keeps every call it saw; each would hold a whole fake database alive.
            clearMocks(db, repository, store, catalog, answers = false, recordedCalls = true, childMocks = false, verificationMarks = false, exclusionRules = false)
            clearStaticMockk(roomKt, answers = false, recordedCalls = true, childMocks = false)
        }
    }

    /** An Emby `/Items` page of [n] movies, shaped like `media-server/emby/movies-page-1.json`. */
    private fun embyPage(n: Int): String = buildString {
        append("{\"Items\":[")
        for (i in 1..n) {
            if (i > 1) append(',')
            append("{\"Name\":\"Movie $i\",\"ServerId\":\"s\",\"Id\":\"$i\",\"Type\":\"Movie\",\"IsFolder\":false,")
            append("\"RunTimeTicks\":${60_000_000_000L + i},\"ProductionYear\":${1990 + i % 30},")
            append("\"ProviderIds\":{\"Tmdb\":\"$i\",\"Imdb\":\"tt$i\"},\"DateCreated\":\"2026-11-02T18:00:00.0000000Z\",")
            append("\"ImageTags\":{\"Primary\":\"tag$i\"},")
            append("\"UserData\":{\"PlaybackPositionTicks\":${if (i % 9 == 0) 12_000_000_000L else 0},\"PlayCount\":${i % 3},")
            append("\"IsFavorite\":false,\"Played\":${i % 3 == 0},\"LastPlayedDate\":\"2026-12-18T20:30:00.0000000Z\"}}")
        }
        append("],\"TotalRecordCount\":$n}")
    }

    private val roomKt = Class.forName("androidx.room.RoomDatabaseKt").kotlin

    @Before fun setUp() = mockkStatic("androidx.room.RoomDatabaseKt")

    @After fun tearDown() = unmockkStatic("androidx.room.RoomDatabaseKt")

    @Test
    fun `media server hot paths stay as fast as their baseline`() {
        Bench.requireRun()
        val suite = Bench.Suite("media-server")

        val server5k = titles(5_000, "s", idEvery = 5)
        val playlist5k = titles(5_000, "p", idEvery = 7)
        suite.case("match.5k") { TitleMatcher.match(server5k, playlist5k) }

        val server20k = titles(20_000, "s", idEvery = 5)
        val playlist20k = titles(20_000, "p", idEvery = 7)
        suite.case("match.20k") { TitleMatcher.match(server20k, playlist20k) }

        suite.case("keys.100k") {
            for (i in 1..100_000) {
                val id = ServerKeys.movieId(i.toString())
                ServerKeys.movieRatingKey(id)
                ServerKeys.isServerMark("m:$id")
                ServerKeys.isServerMark("s:-$i")
            }
        }

        // Emby answers in JSON with ticks and ISO dates: a full library page read into ServerItems.
        val embyPage5k = embyPage(5_000)
        val embyPage20k = embyPage(20_000)
        suite.case("emby.parse.5k") { EmbyParser.page(embyPage5k) }
        suite.case("emby.parse.20k") { EmbyParser.page(embyPage20k) }

        suite.case("emby.keys.100k") {
            for (i in 1..100_000) {
                val key = ServerRef.global("emby-8d3c2f6a", i.toString())
                val id = ServerKeys.movieId(key)
                ServerKeys.movieRatingKey(id)
                ServerKeys.isServerMark("m:$id")
            }
        }

        suite.case("refresh.5k", block = refresh(5_000))
        suite.case("refresh.20k", block = refresh(20_000))

        suite.growth("match.5k", "match.20k", ratio = 4.0)
        suite.growth("refresh.5k", "refresh.20k", ratio = 4.0)
        suite.growth("emby.parse.5k", "emby.parse.20k", ratio = 4.0)
        suite.verify()
    }
}
