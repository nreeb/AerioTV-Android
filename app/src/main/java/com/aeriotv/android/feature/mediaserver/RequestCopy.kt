package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.state.TitleAction
import com.aeriotv.android.core.media.state.TitleActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class RequestCopyViewModel @Inject constructor(
    private val repository: SeerrRepository,
    private val library: MediaServerLibrary,
) : ViewModel() {
    /** Null when there is nothing to offer: no request server, or the media server has the title. */
    suspend fun label(kind: String, itemKey: String, tmdbId: Int): String? {
        if (repository.store.setup.first() == null) return null
        if (library.ratingKeyFor(kind, itemKey) != null) return null
        if (library.copiesOf(kind, tmdbId).serverRatingKey != null) return null
        val detail = repository.detail(tmdbId, kind == "m") ?: return null
        return when (val action = TitleActions.of(false, detail.title.status, detail.title.download)) {
            TitleAction.Request -> "Request for Plex"
            TitleAction.Requested -> "Requested for Plex"
            is TitleAction.Downloading -> "Downloading ${action.percent}%"
            is TitleAction.Play, TitleAction.NotInLibraryYet, TitleAction.Unavailable -> null
        }
    }
}

/**
 * Draws [content] on a playlist title's page when the media server does not have it and it can be
 * requested, or has been. [content] gets the button label and the route of the request page.
 */
@Composable
fun RequestCopy(
    kind: String,
    itemKey: String,
    tmdbId: String?,
    content: @Composable (label: String, route: String) -> Unit,
) {
    val id = tmdbId?.toIntOrNull() ?: return
    val viewModel: RequestCopyViewModel = hiltViewModel()
    val label by produceState<String?>(null, kind, itemKey, id) { value = viewModel.label(kind, itemKey, id) }
    label?.let { content(it, SeerrRoutes.title(id, kind == "m")) }
}
