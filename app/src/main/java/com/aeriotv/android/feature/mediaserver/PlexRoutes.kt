package com.aeriotv.android.feature.mediaserver

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.aeriotv.android.feature.player.VODPlayerScreen

/** Lets the settings page open the library, which sits above the tabs. */
val LocalOpenPlexLibrary = staticCompositionLocalOf<() -> Unit> { {} }

object PlexRoutes {
    const val KEY = "ratingKey"
    const val BROWSE = "media/plex"
    private const val DETAIL = "media/plex/item/{$KEY}"
    private const val PLAY = "media/plex/play/{$KEY}"

    /** One title's screen. */
    fun item(key: String) = "media/plex/item/${Uri.encode(key)}"
    /** Plays one title straight away. */
    fun play(key: String) = "media/plex/play/${Uri.encode(key)}"

    /** [beforePlayback] stops whatever else is playing, as the other players do. */
    fun register(graph: NavGraphBuilder, navController: NavController, beforePlayback: @Composable () -> Unit) {
        SeerrRoutes.register(graph, navController)
        graph.composable(BROWSE) {
            PlexBrowseScreen(onOpen = { navController.navigate(item(it.ratingKey)) })
        }
        graph.composable(DETAIL) {
            PlexDetailScreen(onPlay = { navController.navigate(play(it.ratingKey)) })
        }
        graph.composable(PLAY) {
            beforePlayback()
            val viewModel: PlexPlayViewModel = hiltViewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val error = state.error
            if (error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error) }
            } else {
                VODPlayerScreen(
                    streamUrl = state.url,
                    title = state.title,
                    httpHeaders = state.headers,
                    videoId = state.videoId,
                    onClose = { navController.popBackStack() },
                    loadingMessage = if (state.url.isEmpty()) "Loading..." else null,
                )
            }
        }
    }
}
