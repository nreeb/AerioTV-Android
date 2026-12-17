package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Request server rows know only their own server. A title the library has, from the playlist or the
 * media server, opens the same details page a search result opens; only one it does not have opens
 * the request page. A playlist copy is also marked, so it does not say "Request".
 */
object PlaylistMarks {
    const val NOTE = "In Playlist"

    fun apply(row: DiscoverRow, copies: Map<Int, MediaServerLibrary.Copies>): DiscoverRow {
        val routes = HashMap<Int, String>()
        val marked = HashMap<Int, String>()
        row.items.forEach { title ->
            val copy = copies[title.tmdbId] ?: return@forEach
            routeFor(title.isMovie, copy)?.let { routes[title.tmdbId] = it }
            // Already on the media server: its own badge says more.
            val available = title.status == SeerrStatus.AVAILABLE || title.status == SeerrStatus.PARTIALLY_AVAILABLE
            if (copy.playlistItemKey != null && !available) marked[title.tmdbId] = NOTE
        }
        return if (routes.isEmpty()) row else row.copy(notes = row.notes + marked, routes = routes)
    }

    /** The playlist's page first: it offers the media server's copy and the request as well. */
    fun routeFor(isMovie: Boolean, copies: MediaServerLibrary.Copies): String? =
        playlistRoute(isMovie, copies) ?: copies.serverRatingKey?.let(ServerRoutes::item)

    fun playlistRoute(isMovie: Boolean, copies: MediaServerLibrary.Copies): String? = copies.playlistItemKey?.let {
        if (isMovie) com.aeriotv.android.Routes.movieDetail(it)
        else it.toIntOrNull()?.let(com.aeriotv.android.Routes::seriesDetail)
    }
}

@HiltViewModel
class PlaylistMarksViewModel @Inject constructor(private val library: MediaServerLibrary) : ViewModel() {
    suspend fun copies(titles: List<SeerrTitle>): Map<Int, MediaServerLibrary.Copies> =
        titles.distinctBy { it.tmdbId }.associate {
            it.tmdbId to library.copiesOf(if (it.isMovie) "m" else "s", it.tmdbId, it.title, it.year)
        }
}

@Composable
fun rememberPlaylistMarked(rows: List<DiscoverRow>, viewModel: PlaylistMarksViewModel = hiltViewModel()): List<DiscoverRow> {
    val marked by produceState(rows, rows) {
        value = rows
        if (rows.isEmpty()) return@produceState
        val copies = viewModel.copies(rows.flatMap { it.items })
        value = rows.map { PlaylistMarks.apply(it, copies) }
    }
    return marked
}
