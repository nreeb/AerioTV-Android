package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.aeriotv.android.core.media.MediaServerLibrary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Opens a media server screen by route, above the tabs. */
val LocalOpenServerRoute = staticCompositionLocalOf<(String) -> Unit> { {} }

@HiltViewModel
class ServerCopyViewModel @Inject constructor(private val library: MediaServerLibrary) : ViewModel() {
    suspend fun ratingKey(kind: String, itemKey: String, tmdbId: Int?): String? =
        // Not linked at sync, but the server may have the same TMDB title: the request button already
        // counts that as present, so it has to be playable too.
        library.resolveCopy(kind, itemKey, tmdbId)
}

/**
 * Draws [content] when the media server also has this playlist title, so its screen can offer the
 * server copy next to the playlist one. [kind] is "m" or "s". Draws nothing otherwise.
 */
@Composable
fun ServerCopy(kind: String, itemKey: String, tmdbId: String? = null, content: @Composable (ratingKey: String) -> Unit) {
    val viewModel: ServerCopyViewModel = hiltViewModel()
    val ratingKey by produceState<String?>(null, kind, itemKey, tmdbId) { value = viewModel.ratingKey(kind, itemKey, tmdbId?.toIntOrNull()) }
    ratingKey?.let { content(it) }
}
