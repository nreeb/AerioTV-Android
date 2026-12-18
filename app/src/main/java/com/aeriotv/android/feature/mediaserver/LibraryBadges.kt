package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.ServerKeys
import com.aeriotv.android.feature.movies.MediaItem
import com.aeriotv.android.feature.movies.MediaSubTabViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** The For You badges on the library's own cards, where search and filters mix them with requests. */
object LibraryBadges {
    /** [serverOnly] is a card for the media server's own title; [linked] a playlist one it also has. */
    fun badge(serverOnly: Boolean, linked: Boolean): String =
        SourceBadge.of(onPlex = serverOnly || linked, inPlaylist = !serverOnly)!!
}

@HiltViewModel
class LibraryBadgesViewModel @Inject constructor(private val library: MediaServerLibrary) : ViewModel() {
    /** Moves when what the media server or playlist has was matched again. */
    val revision = library.revision

    /**
     * [items] with badges, read lazily: the server's links are fetched once, and each card is
     * badged when the grid asks for it, so a 2,600-title collection is never walked up front
     * (doing so read every row first and the badges came seconds after the posters).
     */
    suspend fun badged(items: List<MediaItem>): List<MediaItem> {
        val linkedMovies = library.linkedItemKeys("m")
        val linkedSeries = library.linkedItemKeys("s")
        return object : AbstractList<MediaItem>() {
            override val size get() = items.size
            override fun get(index: Int): MediaItem = badge(items[index], linkedMovies, linkedSeries)
        }
    }

    private fun badge(item: MediaItem, linkedMovies: Set<String>, linkedSeries: Set<String>): MediaItem {
        // A request card already says where it stands.
        if (item.note != null) return item
        val series = item.seriesId
        val movie = item.movieUuid
        val serverOnly = movie?.let { ServerKeys.movieRatingKey(it) != null }
            ?: series?.let { ServerKeys.seriesRatingKey(it) != null }
            ?: return item
        val linked = !serverOnly && if (movie != null) movie in linkedMovies else series.toString() in linkedSeries
        return item.copy(badge = LibraryBadges.badge(serverOnly, linked))
    }
}

/** [items] with badges while [show] and a media or request server is set up; unchanged otherwise. */
@Composable
fun rememberLibraryBadged(
    items: List<MediaItem>,
    show: Boolean,
    viewModel: LibraryBadgesViewModel = hiltViewModel(),
    servers: MediaSubTabViewModel = hiltViewModel(),
): List<MediaItem> {
    val enabled by servers.enabled.collectAsStateWithLifecycle()
    val wanted = show && enabled
    val revision by viewModel.revision.collectAsStateWithLifecycle()
    // Kept with the list it was made for: a re-sort has the same size, and its badges must not
    // be drawn over the old order for a frame.
    val badged by produceState<Pair<List<MediaItem>, List<MediaItem>>?>(null, items, wanted, revision) {
        if (wanted) value = items to viewModel.badged(items)
    }
    return badged?.takeIf { wanted && it.first === items }?.second ?: items
}
