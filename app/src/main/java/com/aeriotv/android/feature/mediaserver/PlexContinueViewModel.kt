package com.aeriotv.android.feature.mediaserver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aeriotv.android.core.data.db.dao.MediaServerDao
import com.aeriotv.android.core.data.db.dao.MediaServerDao.ServerStartedRow
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.PlexStartedShows
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

/** Titles partly watched on the media server. Empty, and no work, when none is connected. */
@HiltViewModel
class PlexContinueViewModel @Inject constructor(
    dao: MediaServerDao,
    private val shows: PlexStartedShows,
) : ViewModel() {
    val movies = dao.observeStarted(VodCatalogStore.KIND_MOVIE, LIMIT)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<ServerStartedRow>())

    val episodes = shows.episodes

    /** The TV Shows tab is on screen. */
    fun showsTabShown() = shows.refreshIfStale()

    private companion object {
        const val LIMIT = 24
    }
}
