package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscoverMergeTest {
    private fun title(id: Int, movie: Boolean = true) = SeerrTitle(
        tmdbId = id, isMovie = movie, title = "T$id", year = 2024, posterPath = null,
        overview = null, status = SeerrStatus.UNKNOWN, download = null,
    )

    @Test
    fun oneRowInTheOrderGiven() {
        val row = mergeDiscover(listOf(listOf(title(1), title(2)), listOf(title(3))), movies = true)!!
        assertEquals(DISCOVER_ROW_TITLE, row.title)
        assertEquals(listOf(1, 2, 3), row.items.map { it.tmdbId })
    }

    @Test
    fun aTitleInTwoListsShowsOnceAtItsFirstPlace() {
        val row = mergeDiscover(listOf(listOf(title(1), title(2)), listOf(title(2), title(3))), movies = true)!!
        assertEquals(listOf(1, 2, 3), row.items.map { it.tmdbId })
    }

    @Test
    fun otherKindIsLeftOut() {
        val row = mergeDiscover(listOf(listOf(title(1), title(2, movie = false))), movies = true)!!
        assertEquals(listOf(1), row.items.map { it.tmdbId })
    }

    @Test
    fun nothingLeftIsNoRow() {
        assertNull(mergeDiscover(listOf(emptyList(), listOf(title(2, movie = false))), movies = true))
        assertNull(mergeDiscover(emptyList(), movies = false))
    }
}
