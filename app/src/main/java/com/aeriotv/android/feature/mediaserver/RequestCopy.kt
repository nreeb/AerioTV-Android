package com.aeriotv.android.feature.mediaserver

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.state.DownloadEta
import com.aeriotv.android.core.media.state.TitleAction
import com.aeriotv.android.core.media.state.TitleActions
import com.aeriotv.android.feature.movies.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private val TRAILING_YEAR = Regex("""\s*\(\d{4}\)\s*$""")

@HiltViewModel
class RequestCopyViewModel @Inject constructor(
    private val repository: SeerrRepository,
    private val library: MediaServerLibrary,
) : ViewModel() {
    /** The button to show and the request page it opens. */
    data class Offer(val label: String, val tmdbId: Int)

    /**
     * Null when there is nothing to offer: no request server, or the media server has the title.
     * A playlist often carries no TMDB id, so the request server is searched by title and year then.
     */
    suspend fun offer(kind: String, itemKey: String, tmdbId: Int?, title: String, year: Int?): Offer? {
        if (repository.store.setup.first() == null) return null
        if (library.ratingKeyFor(kind, itemKey) != null) return null
        val id = tmdbId ?: findId(kind == "m", title, year) ?: return null
        if (library.copiesOf(kind, id).serverRatingKey != null) return null
        val detail = repository.detail(id, kind == "m") ?: return null
        val label = when (val action = TitleActions.of(false, detail.title.status, detail.title.download)) {
            TitleAction.Request -> "Request for Plex"
            TitleAction.Requested -> "Requested for Plex"
            is TitleAction.Downloading -> DownloadEta.label(action.percent, action.finishesAtMs, System.currentTimeMillis())
            is TitleAction.Play, TitleAction.NotInLibraryYet, TitleAction.Unavailable -> return null
        }
        return Offer(label, id)
    }

    private suspend fun findId(isMovie: Boolean, title: String, year: Int?): Int? {
        val name = title.replace(TRAILING_YEAR, "").trim()
        if (name.isBlank()) return null
        val wanted = MediaItem(key = "", title = name, year = year, rating = null, posterUrl = null, category = null).sortKey
        return repository.search(name)?.items.orEmpty()
            .filter { it.isMovie == isMovie && year != null && it.year == year }
            .firstOrNull { MediaItem(key = "", title = it.title, year = it.year, rating = null, posterUrl = null, category = null).sortKey == wanted }
            ?.tmdbId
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
    title: String,
    year: Int?,
    content: @Composable (label: String, route: String) -> Unit,
) {
    val id = tmdbId?.toIntOrNull()
    val viewModel: RequestCopyViewModel = hiltViewModel()
    val offer by produceState<RequestCopyViewModel.Offer?>(null, kind, itemKey, id, title, year) {
        value = viewModel.offer(kind, itemKey, id, title, year)
    }
    offer?.let { content(it.label, SeerrRoutes.title(it.tmdbId, kind == "m")) }
}
