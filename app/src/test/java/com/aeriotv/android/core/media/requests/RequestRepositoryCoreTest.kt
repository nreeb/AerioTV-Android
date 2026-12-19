package com.aeriotv.android.core.media.requests

import com.aeriotv.android.core.data.db.dao.PlaylistDao
import com.aeriotv.android.core.data.db.entity.MediaServerItemEntity
import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import com.aeriotv.android.core.media.MediaScope
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrDetail
import com.aeriotv.android.core.media.seerr.SeerrDownload
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.seerr.SeerrRequestItem
import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import com.aeriotv.android.core.media.testing.FakeMediaServerDao
import com.aeriotv.android.core.media.testing.MediaTesting
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RequestRepositoryCoreTest {
    private var requests: List<SeerrRequestItem>? = emptyList()
    private val titles = HashMap<Int, String>()
    private var detailCalls = 0
    private val seerr = mockk<SeerrRepository> {
        coEvery { myRequests() } answers { requests }
        coEvery { detail(any(), any()) } answers {
            detailCalls++
            titles[firstArg()]?.let { SeerrDetail(SeerrTitle(firstArg(), secondArg(), it, 2020, "/p.jpg", null, SeerrStatus.UNKNOWN, null), emptyList()) }
        }
    }
    private lateinit var store: RequestStore
    private val library = mockk<MediaServerLibrary>(relaxed = true)
    private val dao = FakeMediaServerDao()
    private val playlist = mockk<PlaylistEntity> { every { id } returns "pl1" }
    private val playlistDao = mockk<PlaylistDao> { coEvery { firstActive() } returns playlist }
    private lateinit var repo: RequestRepository

    @Before fun setUp() {
        MediaTesting.resetGlobals()
        MediaScope.setPerProfile(false)
        store = RequestStore(MediaTesting.dataStore())
        repo = RequestRepository(seerr, store, library, dao, playlistDao)
        titles[1] = "Dune"
        titles[2] = "Severance"
    }

    @After fun tearDown() = MediaTesting.resetGlobals()

    private fun item(tmdb: Int, status: Int = 2, media: SeerrStatus = SeerrStatus.PROCESSING, movie: Boolean = true, download: SeerrDownload? = null) =
        SeerrRequestItem(tmdb, movie, status, media, download)

    private fun onServer(tmdb: Int, kind: String = "m", seenSec: Long = 0) {
        dao.items["$tmdb"] = MediaServerItemEntity("$tmdb", kind, "x", null, "$tmdb", null, 0, 0, 0, seenSec)
    }

    @Test fun noRequestServerChangesNothing() = runBlocking {
        requests = null
        assertTrue(repo.check().isEmpty())
        assertEquals(0L, repo.checkedAtMs)
        assertEquals(ReadyBoard(), store.board.first())
    }

    @Test fun openRequestsAreNamedOnceAndWaitedFor() = runBlocking {
        requests = listOf(item(1, status = 1), item(2, movie = false, download = SeerrDownload(100, 40)))
        assertTrue(repo.check().isEmpty())
        repo.check()
        assertEquals(2, detailCalls)
        val open = repo.open.value
        assertEquals(listOf("Dune", "Severance"), open.map { it.title.title })
        assertEquals(RequestState.AWAITING_APPROVAL, open[0].state)
        assertEquals(RequestState.DOWNLOADING, open[1].state)
        assertEquals(60, open[1].percent)
        assertTrue(repo.downloading())
        assertTrue(repo.waiting())
        assertTrue(repo.checkedAtMs > 0)
    }

    @Test fun aTitleWithNoPageIsLeftOut() = runBlocking {
        requests = listOf(item(99))
        repo.check()
        assertTrue(repo.all.value.isEmpty())
    }

    @Test fun anArrivalIsAnnouncedOnceWhenTheMediaServerHasIt() = runBlocking {
        requests = listOf(item(1))
        repo.check()
        requests = listOf(item(1, status = 5, media = SeerrStatus.AVAILABLE))
        onServer(1)
        val newly = repo.check()
        assertEquals(listOf("Dune"), newly.map { it.title })
        assertTrue(repo.open.value.isEmpty())
        assertEquals(listOf("movie:1"), repo.board.first().ready.map { it.key })
        assertFalse(repo.waiting())
        assertTrue("told once", repo.check().isEmpty())
    }

    @Test fun arrivedOnTheRequestServerOnlyReadsTheLibraryAgainALimitedNumberOfTimes() = runBlocking {
        requests = listOf(item(1, status = 5, media = SeerrStatus.AVAILABLE))
        repeat(ArrivalRechecks.LIMIT + 2) { repo.check() }
        coVerify(exactly = ArrivalRechecks.LIMIT) { library.refreshNow("pl1") }
        assertEquals(RequestState.NOT_ON_SERVER_YET, repo.open.value.single().state)
    }

    @Test fun aLibraryReadThatFindsTheTitleMakesItReady() = runBlocking {
        requests = listOf(item(1))
        repo.check()
        requests = listOf(item(1, status = 5, media = SeerrStatus.AVAILABLE))
        coEvery { library.refreshNow(any()) } answers { onServer(1) }
        assertEquals(listOf("Dune"), repo.check().map { it.title })
    }

    @Test fun noPlaylistMeansNoLibraryRead() = runBlocking {
        coEvery { playlistDao.firstActive() } returns null
        requests = listOf(item(1, status = 5, media = SeerrStatus.AVAILABLE))
        repo.check()
        coVerify(exactly = 0) { library.refreshNow(any()) }
    }

    @Test fun aDeclinedRequestCanBeClearedFromTheList() = runBlocking {
        requests = listOf(item(1, status = 3), item(2, movie = false))
        repo.check()
        assertEquals(2, repo.open.value.size)
        repo.dismiss("movie:1")
        assertEquals(listOf("tv:2"), repo.open.value.map { it.title.key })
        assertEquals(2, repo.all.value.size)
        repo.check()
        assertEquals("stays cleared", listOf("tv:2"), repo.open.value.map { it.title.key })
    }

    @Test fun forgetClearsEverything() = runBlocking {
        requests = listOf(item(1))
        repo.check()
        repo.forget()
        assertTrue(repo.open.value.isEmpty())
        assertTrue(repo.all.value.isEmpty())
        assertEquals(0L, repo.checkedAtMs)
        assertEquals(ReadyBoard(), store.board.first())
        repo.check()
        assertEquals("names are read again", 2, detailCalls)
    }
}
