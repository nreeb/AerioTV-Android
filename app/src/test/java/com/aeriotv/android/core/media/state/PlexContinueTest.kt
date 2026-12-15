package com.aeriotv.android.core.media.state

import com.aeriotv.android.core.data.db.dao.MediaServerDao.ServerStartedRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlexContinueTest {
    private fun row(rating: String, linked: String? = null) = ServerStartedRow(
        ratingKey = rating, title = "T$rating", year = 2020, tmdbId = null, thumb = null,
        durationMs = 100_000, viewOffsetMs = 10_000, lastViewedAt = 1, linkedItemKey = linked,
    )

    @Test
    fun aServerOnlyMovieUsesItsServerId() {
        val chosen = PlexContinue.choose(listOf(row("5")), emptySet())
        assertEquals(listOf("plex:5"), chosen.map { it.movieId })
        assertTrue(chosen.single().onlyOnServer)
    }

    @Test
    fun aMovieInBothUsesThePlaylistCopy() {
        val chosen = PlexContinue.choose(listOf(row("5", linked = "uuid-1")), emptySet())
        assertEquals(listOf("uuid-1"), chosen.map { it.movieId })
        assertFalse(chosen.single().onlyOnServer)
    }

    @Test
    fun aTitleAlreadyStartedHereIsListedOnce() {
        val chosen = PlexContinue.choose(listOf(row("5", linked = "uuid-1"), row("6")), setOf("uuid-1"))
        assertEquals(listOf("plex:6"), chosen.map { it.movieId })
    }

    @Test
    fun twoServerCopiesOfOneTitleShowOnce() {
        val chosen = PlexContinue.choose(listOf(row("5", linked = "uuid-1"), row("6", linked = "uuid-1")), emptySet())
        assertEquals(1, chosen.size)
    }
}
