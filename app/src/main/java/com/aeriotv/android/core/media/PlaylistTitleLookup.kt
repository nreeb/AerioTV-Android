package com.aeriotv.android.core.media

import com.aeriotv.android.core.data.SourceType
import com.aeriotv.android.core.data.repository.PlaylistRepository
import com.aeriotv.android.core.data.vod.VodCatalogStore
import com.aeriotv.android.core.media.match.MatchTitle
import com.aeriotv.android.core.network.DispatcharrAuthBroker
import com.aeriotv.android.core.network.DispatcharrClient
import com.aeriotv.android.feature.movies.cleanArtTitle
import com.aeriotv.android.feature.movies.yearInTitle
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Asks the Dispatcharr playlist itself for a title by name: one small search, answered with the
 * playlist's current TMDB id and year rather than the copy saved at the last catalog refresh.
 * Null when the active playlist is not Dispatcharr or the search fails.
 */
@Singleton
class PlaylistTitleLookup @Inject constructor(
    private val playlists: PlaylistRepository,
    private val client: DispatcharrClient,
    private val auth: DispatcharrAuthBroker,
) {
    suspend fun find(kind: String, title: String): List<MatchTitle>? {
        val playlist = playlists.activePlaylist() ?: return null
        val type = SourceType.entries.firstOrNull { it.name == playlist.sourceType }
        if (type != SourceType.DispatcharrApiKey && type != SourceType.DispatcharrUserPass) return null
        if (playlist.apiKey.isNullOrBlank()) return null
        val movies = kind == VodCatalogStore.KIND_MOVIE
        val path = if (movies) "movies" else "series"
        val url = playlists.effectiveBaseUrl(playlist).trimEnd('/') + "/api/vod/$path/?search=" +
            URLEncoder.encode(title, "UTF-8") + "&page_size=$PAGE_SIZE&page=1"
        return runCatching {
            auth.withApiKeyRetry(playlist.id) { key ->
                if (movies) {
                    client.getVODMoviesPage(url, key).results.map {
                        MatchTitle(it.uuid, it.tmdbId?.ifBlank { null }, cleanArtTitle(it.displayName), it.year ?: yearInTitle(it.displayName))
                    }
                } else {
                    client.getVODSeriesPage(url, key).results.map {
                        MatchTitle(it.id.toString(), it.tmdbId?.ifBlank { null }, cleanArtTitle(it.name), it.year ?: yearInTitle(it.name))
                    }
                }
            }
        }.getOrNull()
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
