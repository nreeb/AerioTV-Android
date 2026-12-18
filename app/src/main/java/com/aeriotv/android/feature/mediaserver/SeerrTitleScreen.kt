package com.aeriotv.android.feature.mediaserver

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.aeriotv.android.core.media.seerr.SeerrSeason
import com.aeriotv.android.core.media.state.DownloadEta
import com.aeriotv.android.core.media.state.TitleAction
import com.aeriotv.android.ui.settings.dpadFocusRing
import com.aeriotv.android.ui.settings.rememberIsTvDevice

fun seerrPosterUrl(path: String?): String? = path?.let { "https://image.tmdb.org/t/p/w342$it" }

@Composable
fun SeerrTitleScreen(onOpen: (String) -> Unit, viewModel: SeerrTitleViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val arrived by viewModel.arrived.collectAsStateWithLifecycle()
    val clearable by viewModel.clearable.collectAsStateWithLifecycle()
    val isTv = rememberIsTvDevice()
    val firstAction = remember { FocusRequester() }
    LaunchedEffect(state.loading, state.action, state.playlistRoute, state.serverRoute) {
        if (isTv && !state.loading) {
            // The button that had focus may just have been replaced.
            withFrameNanos {}
            runCatching { firstAction.requestFocus() }
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
            .padding(horizontal = if (isTv) 40.dp else 16.dp, vertical = if (isTv) 24.dp else 12.dp),
    ) {
        val detail = state.detail
        if (detail == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                if (state.loading) CircularProgressIndicator()
                else Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.onBackground)
            }
            return@Column
        }
        val title = detail.title
        val missing = detail.seasons.filter { it.requestable }
        // Something is always focusable, so a remote has somewhere to stand.
        var focusGiven = false
        fun focusFirst(): Modifier = if (focusGiven) Modifier else Modifier.focusRequester(firstAction).also { focusGiven = true }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AsyncImage(
                model = seerrPosterUrl(title.posterPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(if (isTv) 140.dp else 100.dp).aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                title.year?.let { Text(it.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                title.overview?.let {
                    Text(it, maxLines = 6, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Wraps: with both copies and a request there can be more buttons than the width takes.
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Every place this can be watched from, then what can be asked for.
                    state.playlistRoute?.let { route ->
                        Action(PlayLabels.playlist("Play"), focusFirst()) { onOpen(com.aeriotv.android.Routes.playing(route)) }
                    }
                    state.serverRoute?.let { route ->
                        Action(PlayLabels.server(resuming = false), focusFirst()) { onOpen(ServerRoutes.playing(route, title.isMovie)) }
                    }
                    if (!title.isMovie) {
                        state.playlistRoute?.let { route -> Action(PlayLabels.PLAYLIST_EPISODES, focusFirst()) { onOpen(route) } }
                        state.serverRoute?.let { route -> Action(PlayLabels.SERVER_EPISODES, focusFirst()) { onOpen(route) } }
                    }
                    val canRequest = state.action == TitleAction.Request ||
                        (state.action as? TitleAction.Play)?.canRequestMore == true
                    when {
                        canRequest && (title.isMovie || missing.isNotEmpty()) -> Action(
                            when {
                                state.sending -> "Requesting..."
                                title.isMovie -> "Request"
                                missing.size == detail.seasons.size -> "Request All Seasons"
                                else -> "Request Missing Seasons"
                            },
                            focusFirst(),
                        ) { viewModel.request(null) }
                        // A status, drawn as a button so it can hold the remote's focus.
                        else -> statusLabel(state.action)?.let { Action(it, focusFirst()) {} }
                    }
                    if (arrived) Action("Remove from Ready to Watch") { viewModel.dismissArrival() }
                    if (clearable) Action("Remove from My Requests") { viewModel.dismissArrival() }
                }
                state.message?.let { Text(it, color = MaterialTheme.colorScheme.tertiary) }
            }
        }
        LazyColumn(contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(detail.seasons, key = { it.number }) { season ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Season ${season.number}", Modifier.width(140.dp), color = MaterialTheme.colorScheme.onBackground)
                    if (season.requestable) Action("Request") { viewModel.request(listOf(season.number)) }
                    else Text(seasonLabel(season), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Action(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.dpadFocusRing(RoundedCornerShape(50))) { Text(label) }
}

private fun statusLabel(action: TitleAction): String? = when (action) {
    is TitleAction.Play -> null
    TitleAction.Request -> "Nothing Left to Request"
    TitleAction.Requested -> "Requested"
    is TitleAction.Downloading -> DownloadEta.label(action.percent, action.finishesAtMs, System.currentTimeMillis())
    TitleAction.NotInLibraryYet -> "Not in Plex Yet"
    TitleAction.Unavailable -> "Not Available"
}

private fun seasonLabel(season: SeerrSeason): String = if (season.available) SourceBadge.PLEX else "Requested"
