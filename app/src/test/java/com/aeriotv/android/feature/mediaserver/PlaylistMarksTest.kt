package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import com.aeriotv.android.feature.movies.MediaItem
import com.aeriotv.android.feature.ondemand.OnDemandViewModel.PlaylistCopy
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistMarksTest {
    private fun title(id: Int, status: SeerrStatus = SeerrStatus.UNKNOWN) =
        SeerrTitle(tmdbId = id, isMovie = true, title = "T$id", year = 2020, posterPath = null, overview = null, status = status, download = null)

    private fun copy(id: Int, byId: Boolean, year: Int? = 2020) = PlaylistCopy(
        MediaItem(key = "m$id", title = "T$id", year = year, rating = null, posterUrl = null, category = null),
        byId,
    )

    @Test fun marksWhatThePlaylistHasUnlessTheServerHasItOrTheNameIsARemake() {
        val row = DiscoverRow("Trending", listOf(title(1), title(2), title(3, SeerrStatus.AVAILABLE), title(4)), mapOf(1 to "Request", 3 to "Available"))
        val marked = PlaylistMarks.apply(row, mapOf(1 to copy(1, true), 2 to copy(2, false, 1990), 3 to copy(3, true)))
        assertEquals(mapOf(1 to "In Playlist", 3 to "Available"), marked.notes)
    }
}
