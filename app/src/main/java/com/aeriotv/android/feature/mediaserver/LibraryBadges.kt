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
    /** [onServer] wins: a title in both places says it is on the media server, as For You does. */
    fun badge(onServer: Boolean): String = if (onServer) "Available" else PlaylistMarks.NOTE
}

@HiltViewModel
class LibraryBadgesViewModel @Inject constructor(private val library: MediaServerLibrary) : ViewModel() {
    suspend fun badged(items: List<MediaItem>): List<MediaItem> = items.map { item ->
        // A request card already says where it stands.
        if (item.note != null) return@map item
        val series = item.seriesId
        val onServer = item.movieUuid?.let { ServerKeys.movieRatingKey(it) != null || library.ratingKeyFor("m", it) != null }
            ?: series?.let { ServerKeys.seriesRatingKey(it) != null || library.ratingKeyFor("s", it.toString()) != null }
            ?: return@map item
        item.copy(badge = LibraryBadges.badge(onServer))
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
    val badged by produceState(items, items, wanted) {
        value = items
        if (wanted) value = viewModel.badged(items)
    }
    // Never a stale list: the badged one is shown only once it matches [items].
    return if (wanted && badged.size == items.size && badged.indices.all { badged[it].key == items[it].key }) badged else items
}
