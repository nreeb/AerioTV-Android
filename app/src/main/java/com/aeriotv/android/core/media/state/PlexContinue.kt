package com.aeriotv.android.core.media.state

import com.aeriotv.android.core.data.db.dao.MediaServerDao.ServerStartedRow
import com.aeriotv.android.core.media.ServerKeys

/** One partly watched movie from the media server, as Continue Watching shows it. */
data class PlexStarted(
    val row: ServerStartedRow,
    /** The movie's id in the app: the playlist copy when there is one, else the server's own. */
    val movieId: String,
    val onlyOnServer: Boolean,
)

object PlexContinue {
    /**
     * The server's partly watched movies that Continue Watching does not already hold. A title
     * started in this app is listed once, with this app's progress; [alreadyListed] are those ids.
     */
    fun choose(started: List<ServerStartedRow>, alreadyListed: Set<String>): List<PlexStarted> =
        started.mapNotNull { row ->
            val linked = row.linkedItemKey
            val id = linked ?: ServerKeys.movieId(row.ratingKey)
            if (id in alreadyListed) null else PlexStarted(row, id, onlyOnServer = linked == null)
        }.distinctBy { it.movieId }

    /**
     * One entry per show: the episode most recently played. A show also in the playlist that
     * Continue Watching already holds from this app is left out ([alreadyListed] are series ids).
     */
    fun chooseEpisodes(started: List<PlexStartedEpisode>, alreadyListed: Set<String>): List<PlexStartedEpisode> =
        started.filter { (it.linkedSeriesKey ?: ServerKeys.seriesId(it.showKey)?.toString()) !in alreadyListed }
            .sortedByDescending { it.lastViewedAt }
            .distinctBy { it.showKey }
}

/** An episode partly watched on the media server. */
data class PlexStartedEpisode(
    val episodeKey: String,
    val showKey: String,
    val showTitle: String,
    val showThumb: String?,
    val season: Int?,
    val episode: Int?,
    val viewOffsetMs: Long,
    val durationMs: Long,
    val lastViewedAt: Long,
    /** The playlist's id for the same show, when it has one. */
    val linkedSeriesKey: String?,
) {
    /** The show's id in the app: the playlist copy when there is one, else the server's own. */
    val seriesId: String get() = linkedSeriesKey ?: ServerKeys.seriesId(showKey)?.toString() ?: showKey
}
