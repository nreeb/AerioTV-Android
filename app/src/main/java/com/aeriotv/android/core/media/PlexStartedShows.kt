package com.aeriotv.android.core.media

import com.aeriotv.android.core.data.db.dao.MediaServerDao
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.state.PlexStartedEpisode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Episodes the media server says this account is part way through, for Continue Watching. A
 * server lists a show but not where you are in it, so this asks for it. With nothing signed in
 * there is no request.
 */
@Singleton
class PlexStartedShows @Inject constructor(
    private val repository: MediaServerRepository,
    private val dao: MediaServerDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Mutex()
    @Volatile private var lastMs = 0L

    private val _episodes = MutableStateFlow<List<PlexStartedEpisode>>(emptyList())
    val episodes: StateFlow<List<PlexStartedEpisode>> = _episodes.asStateFlow()

    /** The TV Shows tab came on screen: look again if it has been a minute. */
    fun refreshIfStale() {
        if (System.currentTimeMillis() - lastMs < MIN_GAP_MS) return
        scope.launch { refresh() }
    }

    private suspend fun refresh() = lock.withLock {
        runCatching {
            lastMs = System.currentTimeMillis()
            val session = repository.session() ?: run { _episodes.value = emptyList(); return@runCatching }
            val deck = session.client.onDeck(session.link, session.token) ?: return@runCatching
            _episodes.value = deck.mapNotNull { e ->
                val show = e.showKey ?: return@mapNotNull null
                if (e.viewOffsetMs <= 0L) return@mapNotNull null
                PlexStartedEpisode(
                    episodeKey = e.ratingKey, showKey = show, showTitle = e.showTitle ?: return@mapNotNull null,
                    showThumb = e.showThumb, season = e.season, episode = e.episode,
                    viewOffsetMs = e.viewOffsetMs, durationMs = e.durationMs, lastViewedAt = e.lastViewedAt,
                    linkedSeriesKey = dao.linkedItemKey(VodCatalogStore.KIND_SERIES, show),
                )
            }
        }
    }

    private companion object {
        const val MIN_GAP_MS = 60_000L
    }
}
