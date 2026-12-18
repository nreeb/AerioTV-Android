package com.aeriotv.android.feature.mediaserver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.aeriotv.android.core.media.server.ServerItem
import com.aeriotv.android.core.media.server.ServerItemType
import com.aeriotv.android.ui.settings.dpadFocusRing
import com.aeriotv.android.ui.settings.rememberIsTvDevice

@Composable
private fun Poster(poster: ServerPoster?, modifier: Modifier) {
    val context = LocalContext.current
    val request = remember(poster) {
        poster?.let {
            val headers = NetworkHeaders.Builder()
            it.headers.forEach { (name, value) -> headers[name] = value }
            ImageRequest.Builder(context).data(it.url).httpHeaders(headers.build()).build()
        }
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
private fun Message(text: String?, loading: Boolean, modifier: Modifier = Modifier) {
    if (!loading && text == null) return
    Box(modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        if (loading) CircularProgressIndicator() else Text(text.orEmpty(), color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
fun ServerBrowseScreen(onOpen: (ServerItem) -> Unit, viewModel: ServerBrowseViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isTv = rememberIsTvDevice()
    val firstChip = remember { FocusRequester() }
    val returnTo = remember { FocusRequester() }
    var lastOpened by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.libraries.isNotEmpty()) {
        if (isTv && state.libraries.isNotEmpty()) {
            // The grid needs a frame to lay the opened poster out again.
            withFrameNanos {}
            if (lastOpened == null || runCatching { returnTo.requestFocus() }.isFailure) {
                runCatching { firstChip.requestFocus() }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
            .padding(horizontal = if (isTv) 40.dp else 12.dp, vertical = if (isTv) 24.dp else 8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.libraries.forEachIndexed { index, library ->
                FilterChip(
                    selected = library.key == state.selected,
                    onClick = { viewModel.select(library.key) },
                    label = { Text(library.title) },
                    modifier = Modifier
                        .then(if (index == 0) Modifier.focusRequester(firstChip) else Modifier)
                        .dpadFocusRing(RoundedCornerShape(8.dp)),
                )
            }
        }
        Message(state.error, loading = state.loading && state.items.isEmpty())
        LazyVerticalGrid(
            columns = GridCells.Adaptive(if (isTv) 130.dp else 110.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.items, key = { it.ratingKey }) { item ->
                // Ask for the next page a couple of rows before the end.
                if (item.ratingKey == state.items.getOrNull(state.items.size - PREFETCH)?.ratingKey) {
                    LaunchedEffect(state.items.size) { viewModel.loadMore() }
                }
                Column(
                    Modifier
                        .then(if (item.ratingKey == lastOpened) Modifier.focusRequester(returnTo) else Modifier)
                        .dpadFocusRing(RoundedCornerShape(8.dp))
                        .clickable {
                            lastOpened = item.ratingKey
                            onOpen(item)
                        }
                        .padding(4.dp),
                ) {
                    Poster(remember(item.ratingKey) { viewModel.poster(item) }, Modifier.fillMaxWidth())
                    Text(
                        text = item.title,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

@Composable
fun ServerDetailScreen(
    onPlay: (ServerItem) -> Unit,
    onPlayFromStart: (ServerItem) -> Unit = onPlay,
    onOpenPlaylist: (String) -> Unit = {},
    onBrowsePlaylist: (String) -> Unit = {},
    /** Set when "Play from Plex" was pressed for a show on another page. */
    autoPlay: Boolean = false,
    viewModel: ServerDetailViewModel = hiltViewModel(),
    continueVm: ServerContinueViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isTv = rememberIsTvDevice()
    val firstAction = remember { FocusRequester() }
    val rowKeys by continueVm.rowKeys.collectAsStateWithLifecycle()
    var lastPlayed by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.loading) {
        if (isTv && !state.loading && state.error == null) {
            withFrameNanos {}
            runCatching { firstAction.requestFocus() }
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
            .padding(horizontal = if (isTv) 40.dp else 16.dp, vertical = if (isTv) 24.dp else 12.dp),
    ) {
        Message(state.error, state.loading)
        val item = state.item ?: return@Column
        // A show opens on the episode to watch next: the one part way through, else the next unwatched.
        val next = remember(state.episodes) { com.aeriotv.android.core.media.plex.ServerNextEpisode.pick(state.episodes) }
        var autoPlayed by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(next?.first?.ratingKey) {
            val episode = next?.first ?: return@LaunchedEffect
            if (!autoPlay || autoPlayed) return@LaunchedEffect
            autoPlayed = true
            lastPlayed = episode.ratingKey
            onPlay(episode)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Poster(state.poster, Modifier.width(if (isTv) 140.dp else 100.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                item.year?.let { Text(it.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (item.type == ServerItemType.SHOW && state.episodes.any { it.viewCount > 0 || it.viewOffsetMs > 0 }) {
                    NextEpisodeNote(item.tmdbId, item.title, item.year)
                }
                item.summary?.let {
                    Text(it, maxLines = 6, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val movie = item.type == ServerItemType.MOVIE
                val episode = next?.takeIf { item.type == ServerItemType.SHOW }
                val resuming = if (movie) item.viewOffsetMs > 0 && item.viewCount == 0 else episode?.second == true
                // Wraps on a narrow phone rather than squeezing either button.
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.playlistRoute?.let { route ->
                        Button(
                            onClick = { onOpenPlaylist(route) },
                            modifier = Modifier.dpadFocusRing(RoundedCornerShape(50)),
                        ) { Text(PlayLabels.playlist("Play")) }
                    }
                    if (movie) {
                        Button(
                            onClick = { onPlay(item) },
                            modifier = Modifier.focusRequester(firstAction).dpadFocusRing(RoundedCornerShape(50)),
                        ) { Text(PlayLabels.server(resuming)) }
                    }
                    episode?.let { (ep, started) ->
                        Button(
                            onClick = { lastPlayed = ep.ratingKey; onPlay(ep) },
                            modifier = Modifier.focusRequester(firstAction).dpadFocusRing(RoundedCornerShape(50)),
                        ) { Text(PlayLabels.serverEpisode(started, ep.season, ep.episode)) }
                    }
                }
                if (!movie) {
                    state.playlistRoute?.let { route ->
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onBrowsePlaylist(route) },
                            modifier = Modifier.dpadFocusRing(RoundedCornerShape(50)),
                        ) { Text(PlayLabels.PLAYLIST_EPISODES) }
                    }
                }
                if (resuming) {
                    Button(
                        onClick = {
                            val target = if (movie) item else episode?.first ?: return@Button
                            if (!movie) lastPlayed = target.ratingKey
                            onPlayFromStart(target)
                        },
                        modifier = Modifier.dpadFocusRing(RoundedCornerShape(50)),
                    ) { Text("Play from Beginning") }
                }
                if (item.ratingKey in rowKeys) {
                    Button(
                        onClick = {
                            continueVm.hideRating(item.ratingKey)
                            runCatching { firstAction.requestFocus() }
                        },
                        modifier = Modifier.dpadFocusRing(RoundedCornerShape(50)),
                    ) { Text("Remove from Continue Watching") }
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp)) {
            items(state.episodes, key = { it.ratingKey }) { episode ->
                Text(
                    text = "S${episode.season ?: 0} E${episode.episode ?: 0}  ${episode.title}",
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (next == null && episode.ratingKey == (lastPlayed ?: state.episodes.first().ratingKey)) {
                                Modifier.focusRequester(firstAction)
                            } else {
                                Modifier
                            },
                        )
                        .dpadFocusRing(RoundedCornerShape(8.dp))
                        .clickable {
                            lastPlayed = episode.ratingKey
                            onPlay(episode)
                        }
                        .padding(12.dp),
                )
            }
        }
    }
}

private const val PREFETCH = 14
