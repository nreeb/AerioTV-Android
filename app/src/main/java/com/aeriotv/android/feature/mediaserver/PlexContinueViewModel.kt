package com.aeriotv.android.feature.mediaserver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aeriotv.android.core.data.db.dao.MediaServerDao
import com.aeriotv.android.core.data.db.dao.MediaServerDao.ServerStartedRow
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.PlexContinueStore
import com.aeriotv.android.core.media.PlexStartedShows
import com.aeriotv.android.core.media.ServerKeys
import com.aeriotv.android.core.media.state.ContinueHide
import com.aeriotv.android.core.media.state.PlexStartedEpisode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Titles partly watched on the media server. Empty, and no work, when none is connected. */
@HiltViewModel
class PlexContinueViewModel @Inject constructor(
    dao: MediaServerDao,
    private val shows: PlexStartedShows,
    private val store: PlexContinueStore,
) : ViewModel() {
    val movies = combine(dao.observeStarted(VodCatalogStore.KIND_MOVIE, LIMIT), store.hidden) { rows, hidden ->
        rows.filter { ContinueHide.visible(it.lastViewedAt, hidden[ContinueHide.movieKey(it.ratingKey)]) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<ServerStartedRow>())

    val episodes = combine(shows.episodes, store.hidden) { list, hidden ->
        list.filter { ContinueHide.visible(it.lastViewedAt, hidden[ContinueHide.showKey(it.showKey)]) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<PlexStartedEpisode>())

    /** The TV Shows tab is on screen. */
    fun showsTabShown() = shows.refreshIfStale()

    /**
     * Takes the Continue Watching entry with this id (as the screens name it) off the row. Nothing
     * happens for an id that is not a server entry, and nothing is sent to the server.
     */
    fun hide(videoId: String) {
        viewModelScope.launch {
            val movie = movies.value.firstOrNull { (it.linkedItemKey ?: ServerKeys.movieId(it.ratingKey)) == videoId }
            if (movie != null) {
                store.hide(ContinueHide.movieKey(movie.ratingKey), movie.lastViewedAt)
                return@launch
            }
            val episode = episodes.value.firstOrNull { ServerKeys.movieId(it.episodeKey) == videoId }
            if (episode != null) store.hide(ContinueHide.showKey(episode.showKey), episode.lastViewedAt)
        }
    }

    private companion object {
        const val LIMIT = 24
    }
}
