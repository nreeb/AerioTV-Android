package com.aeriotv.android.core.media.requests

import com.aeriotv.android.core.data.db.dao.MediaServerDao
import com.aeriotv.android.core.data.db.dao.PlaylistDao
import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrDetail
import com.aeriotv.android.core.media.seerr.SeerrDownload
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.seerr.SeerrRequestItem
import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reading this person's requests, naming them, and telling what has arrived. */
class RequestRepositoryTest {
    private val board = MutableStateFlow(ReadyBoard())
    private val store = mockk<RequestStore>(relaxed = true).also { s ->
        every { s.board } returns board
        coEvery { s.edit(any()) } coAnswers { board.value = firstArg<(ReadyBoard) -> ReadyBoard>()(board.value) }
        coEvery { s.clearBoard() } coAnswers { board.value = ReadyBoard() }
    }
    private var items: List<SeerrRequestItem>? = emptyList()
    private val detailsAsked = mutableListOf<Int>()
    private val seerr = mockk<SeerrRepository>().also { s ->
        coEvery { s.myRequests() } answers { items }
        coEvery { s.detail(any(), any()) } coAnswers {
            val id = firstArg<Int>()
            detailsAsked += id
            if (id == 404) null
            else SeerrDetail(SeerrTitle(id, secondArg(), "Title $id", 2026, "/p$id.png", null, SeerrStatus.UNKNOWN, null), emptyList())
        }
    }
    /** tmdb id to when the media server last saw it watched, in seconds; absent when not on the server. */
    private val onServer = mutableMapOf<String, Long>()
    private val dao = mockk<MediaServerDao>().also { d ->
        coEvery { d.serverViewedAt(any(), any()) } answers { onServer["${firstArg<String>()}:${secondArg<String>()}"] }
    }
    private val library = mockk<MediaServerLibrary>(relaxed = true)
    private val playlist = mockk<PlaylistEntity>().also { every { it.id } returns "pl" }
    private val playlistDao = mockk<PlaylistDao>().also { coEvery { it.firstActive() } returns playlist }

    private val repo = RequestRepository(seerr, store, library, dao, playlistDao)

    private fun movie(id: Int, status: Int, media: SeerrStatus, download: SeerrDownload? = null) =
        SeerrRequestItem(id, true, status, media, download)

    private fun movieOnServer(id: Int, seenSec: Long = 0) {
        onServer["${VodCatalogStore.KIND_MOVIE}:$id"] = seenSec
    }

    @Test
    fun `with no answer from the request server nothing changes`() = runBlocking {
        items = null
        assertTrue(repo.check().isEmpty())
        assertTrue(repo.open.value.isEmpty())
        assertEquals(0L, repo.checkedAtMs)
        assertFalse(repo.waiting())
    }

    @Test
    fun `each request gets its title's name, read once`() = runBlocking {
        items = listOf(movie(1, 1, SeerrStatus.PENDING), movie(404, 2, SeerrStatus.PROCESSING))
        repo.check()
        repo.check()
        assertEquals(listOf(1, 404, 404), detailsAsked)
        val open = repo.open.value.single()
        assertEquals(RequestedTitle(1, true, "Title 1", 2026, "/p1.png"), open.title)
        assertEquals(RequestState.AWAITING_APPROVAL, open.state)
        assertTrue(repo.checkedAtMs > 0)
    }

    @Test
    fun `download progress is passed on and counts as downloading`() = runBlocking {
        items = listOf(movie(2, 2, SeerrStatus.PROCESSING, SeerrDownload(100, 40, 1234L)))
        repo.check()
        val open = repo.open.value.single()
        assertEquals(RequestState.DOWNLOADING, open.state)
        assertEquals(60, open.percent)
        assertEquals(1234L, open.finishesAtMs)
        assertTrue(repo.downloading())
        assertTrue(repo.waiting())
    }

    @Test
    fun `a title seen waiting and then on the media server is announced once`() = runBlocking {
        items = listOf(movie(3, 2, SeerrStatus.PROCESSING))
        assertTrue(repo.check().isEmpty())
        items = listOf(movie(3, 5, SeerrStatus.AVAILABLE))
        movieOnServer(3)
        assertEquals(listOf(3), repo.check().map { it.tmdbId })
        assertTrue(repo.check().isEmpty())
        assertEquals(listOf(3), board.value.ready.map { it.tmdbId })
        assertTrue(repo.open.value.isEmpty())
        assertEquals(RequestState.READY, repo.all.value.single().state)
    }

    @Test
    fun `an arrival missing from the media server makes the library be read, a few times at most`() = runBlocking {
        items = listOf(movie(4, 5, SeerrStatus.AVAILABLE))
        repeat(7) { repo.check() }
        coVerify(exactly = ArrivalRechecks.LIMIT) { library.refreshNow("pl") }
        assertEquals(RequestState.NOT_ON_SERVER_YET, repo.open.value.single().state)
    }

    @Test
    fun `a library read that finds the title counts at once`() = runBlocking {
        items = listOf(movie(5, 2, SeerrStatus.PROCESSING))
        repo.check()
        items = listOf(movie(5, 5, SeerrStatus.AVAILABLE))
        coEvery { library.refreshNow("pl") } coAnswers { movieOnServer(5) }
        assertEquals(listOf(5), repo.check().map { it.tmdbId })
    }

    @Test
    fun `with no active playlist the library is not read`() = runBlocking {
        coEvery { playlistDao.firstActive() } returns null
        items = listOf(movie(4, 5, SeerrStatus.AVAILABLE))
        repo.check()
        coVerify(exactly = 0) { library.refreshNow(any()) }
    }

    @Test
    fun `a title watched on the media server after it arrived leaves the ready list`() = runBlocking {
        items = listOf(movie(6, 2, SeerrStatus.PROCESSING))
        repo.check()
        items = listOf(movie(6, 5, SeerrStatus.AVAILABLE))
        movieOnServer(6)
        repo.check()
        movieOnServer(6, seenSec = System.currentTimeMillis() / 1000 + 60)
        repo.check()
        assertTrue(board.value.ready.isEmpty())
        assertTrue("movie:6" in board.value.dismissed)
    }

    @Test
    fun `a cleared declined request leaves my requests`() = runBlocking {
        items = listOf(movie(7, 3, SeerrStatus.UNKNOWN), movie(8, 1, SeerrStatus.PENDING))
        repo.check()
        assertEquals(listOf(7, 8), repo.open.value.map { it.title.tmdbId })
        repo.dismiss("movie:7")
        assertEquals(listOf(8), repo.open.value.map { it.title.tmdbId })
        assertEquals(2, repo.all.value.size)
    }

    @Test
    fun `forgetting the server clears everything`() = runBlocking {
        items = listOf(movie(9, 1, SeerrStatus.PENDING))
        repo.check()
        repo.forget()
        assertTrue(repo.open.value.isEmpty())
        assertTrue(repo.all.value.isEmpty())
        assertEquals(0L, repo.checkedAtMs)
        coVerify { store.clearBoard() }
        // Names are read again after forgetting.
        repo.check()
        assertEquals(listOf(9, 9), detailsAsked)
    }

    @Test
    fun `shows are looked up as series`() = runBlocking {
        items = listOf(SeerrRequestItem(10, false, 2, SeerrStatus.PARTIALLY_AVAILABLE, null, seasonsDone = true))
        onServer["${VodCatalogStore.KIND_SERIES}:10"] = 0
        repo.check()
        assertEquals(RequestState.READY, repo.all.value.single().state)
        assertEquals("tv:10", repo.all.value.single().title.key)
    }
}
