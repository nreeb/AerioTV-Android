package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.feature.ondemand.OnDemandViewModel

/**
 * Request server rows know only their own server, so a title the playlist has would still say
 * "Request". Those are marked; the title's page offers the playlist's copy beside everything else.
 */
object PlaylistMarks {
    const val NOTE = "In Playlist"

    fun apply(row: DiscoverRow, copies: Map<Int, OnDemandViewModel.PlaylistCopy>): DiscoverRow {
        val mine = row.items.mapNotNull { title ->
            // Already on the media server: its own badge says more.
            if (title.status == SeerrStatus.AVAILABLE || title.status == SeerrStatus.PARTIALLY_AVAILABLE) return@mapNotNull null
            val copy = copies[title.tmdbId] ?: return@mapNotNull null
            // A name alone is not enough when the years differ: that is a remake.
            val year = copy.item.year
            if (!copy.byId && year != null && title.year != null && year != title.year) return@mapNotNull null
            title.tmdbId
        }
        if (mine.isEmpty()) return row
        return row.copy(notes = row.notes + mine.associateWith { NOTE })
    }
}

@Composable
fun rememberPlaylistMarked(rows: List<DiscoverRow>, movies: Boolean, viewModel: OnDemandViewModel): List<DiscoverRow> {
    val marked by produceState(rows, rows, movies) {
        value = rows
        if (rows.isEmpty()) return@produceState
        val copies = viewModel.playlistCopies(movies, rows.flatMap { it.items }.associate { it.tmdbId to it.title })
        value = rows.map { PlaylistMarks.apply(it, copies) }
    }
    return marked
}
