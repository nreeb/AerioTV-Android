package com.aeriotv.android.feature.mediaserver

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aeriotv.android.core.media.MediaServerRepository
import com.aeriotv.android.core.media.PlexSession
import com.aeriotv.android.core.media.plex.PlexItem
import com.aeriotv.android.core.media.plex.PlexItemType
import com.aeriotv.android.core.media.plex.PlexLibrary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val UNREACHABLE = "Your Plex server cannot be reached right now."
private const val POSTER_WIDTH = 240

/** A poster to draw: the address and the headers that open it. */
data class PlexPoster(val url: String, val headers: Map<String, String>)

private fun PlexSession.poster(item: PlexItem): PlexPoster? = item.thumb?.let {
    PlexPoster(client.posterUrl(link, it, POSTER_WIDTH), client.playbackHeaders(token))
}

data class PlexBrowseState(
    val libraries: List<PlexLibrary> = emptyList(),
    val selected: String? = null,
    val items: List<PlexItem> = emptyList(),
    val total: Int = 0,
    val loading: Boolean = true,
    val error: String? = null,
)

/** One library at a time, a page at a time. */
@HiltViewModel
class PlexBrowseViewModel @Inject constructor(
    private val repository: MediaServerRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(PlexBrowseState())
    val state = _state.asStateFlow()

    private var session: PlexSession? = null
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = PlexBrowseState()
            val current = repository.session() ?: return@launch fail(UNREACHABLE)
            session = current
            val all = current.client.libraries(current.link, current.token) ?: return@launch fail(UNREACHABLE)
            val chosen = current.setup.libraryKeys
            val libraries = all.filter { chosen == null || it.key in chosen }
            val first = libraries.firstOrNull() ?: return@launch fail("No libraries are turned on.")
            _state.update { it.copy(libraries = libraries) }
            select(first.key)
        }
    }

    fun select(key: String) {
        loadJob?.cancel()
        _state.update { it.copy(selected = key, items = emptyList(), total = 0, loading = false, error = null) }
        loadMore()
    }

    fun loadMore() {
        val current = session ?: return
        val state = _state.value
        val key = state.selected ?: return
        if (state.loading || (state.items.isNotEmpty() && state.items.size >= state.total)) return
        _state.update { it.copy(loading = true) }
        loadJob = viewModelScope.launch {
            val page = current.client.libraryPage(current.link, current.token, key, state.items.size, PAGE_SIZE)
                ?: return@launch fail(UNREACHABLE)
            _state.update {
                // A short page ends the list even if the server's total says otherwise.
                val items = it.items + page.items
                it.copy(items = items, total = if (page.items.isEmpty()) items.size else page.totalSize, loading = false)
            }
        }
    }

    fun poster(item: PlexItem): PlexPoster? = session?.poster(item)

    private fun fail(message: String) {
        _state.update { it.copy(loading = false, error = message) }
    }

    private companion object {
        const val PAGE_SIZE = 60
    }
}

data class PlexDetailState(
    val item: PlexItem? = null,
    val episodes: List<PlexItem> = emptyList(),
    val poster: PlexPoster? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class PlexDetailViewModel @Inject constructor(
    private val repository: MediaServerRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val ratingKey: String = savedState.get<String>(PlexRoutes.KEY).orEmpty()
    private val _state = MutableStateFlow(PlexDetailState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = repository.session()
            val item = session?.client?.item(session.link, session.token, ratingKey)
            if (session == null || item == null) {
                _state.value = PlexDetailState(loading = false, error = UNREACHABLE)
                return@launch
            }
            val episodes = if (item.type == PlexItemType.SHOW) {
                session.client.episodes(session.link, session.token, ratingKey).orEmpty()
            } else {
                emptyList()
            }
            _state.value = PlexDetailState(item, episodes, session.poster(item), loading = false)
        }
    }
}

data class PlexPlayState(
    val url: String = "",
    val headers: Map<String, String> = emptyMap(),
    val title: String = "",
    val posterUrl: String? = null,
    val error: String? = null,
    /** Set once the file is known, so the player resumes from the server's position. */
    val videoId: String? = null,
)

@HiltViewModel
class PlexPlayViewModel @Inject constructor(
    private val repository: MediaServerRepository,
    private val watch: com.aeriotv.android.core.media.MediaServerWatch,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val ratingKey: String = savedState.get<String>(PlexRoutes.KEY).orEmpty()
    private val fromStart: Boolean = savedState.get<Boolean>("fromStart") == true
    private val _state = MutableStateFlow(PlexPlayState())
    val state = _state.asStateFlow()
    private var registered: String? = null

    init {
        viewModelScope.launch {
            val session = repository.session()
            val item = session?.client?.item(session.link, session.token, ratingKey)
            val part = item?.partKey
            _state.value = if (session != null && item != null && part != null) {
                val original = session.client.playbackUrl(session.link, part)
                val route = com.aeriotv.android.core.media.plex.PlexAccess.route(session.link.connection)
                val transcoding = java.util.concurrent.atomic.AtomicBoolean(false)
                registered = original
                com.aeriotv.android.feature.player.StreamFixes.register(original) { code, status ->
                    when (val fix = com.aeriotv.android.core.media.plex.PlexPlayback.fixFor(code, status, route, transcoding.get())) {
                        com.aeriotv.android.core.media.plex.PlexFix.UseTranscode -> {
                            transcoding.set(true)
                            com.aeriotv.android.feature.player.PlayerFix.Alternate(
                                session.client.transcodeUrl(session.link, ratingKey, java.util.UUID.randomUUID().toString()),
                            )
                        }
                        is com.aeriotv.android.core.media.plex.PlexFix.Explain -> com.aeriotv.android.feature.player.PlayerFix.Say(fix.text)
                        null -> null
                    }
                }
                PlexPlayState(
                    url = original,
                    headers = session.client.playbackHeaders(session.token),
                    title = item.title,
                    videoId = watch.opening(ratingKey, if (fromStart) 0L else item.viewOffsetMs, item.durationMs),
                )
            } else {
                PlexPlayState(error = if (item == null) UNREACHABLE else "Plex has no file to play for this title.")
            }
        }
    }

    override fun onCleared() {
        registered?.let(com.aeriotv.android.feature.player.StreamFixes::unregister)
    }
}
