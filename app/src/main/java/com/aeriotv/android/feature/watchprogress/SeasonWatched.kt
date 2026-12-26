package com.aeriotv.android.feature.watchprogress

import com.aeriotv.android.core.data.db.entity.WatchProgressEntity

/** One episode of a season being marked, as its page shows it. */
class SeasonEpisode(
    val videoId: String,
    val title: String,
    val posterUrl: String?,
    val seasonNumber: Int,
    val episodeNumber: Int,
    /** Shown as watched now, on this device or a media server. */
    val watched: Boolean,
)

/** The finished row of an episode marked as watched, on top of the [existing] one if there is any. */
fun finishedRow(
    episode: SeasonEpisode,
    seriesId: String?,
    existing: WatchProgressEntity?,
    playlistId: String?,
    now: Long,
): WatchProgressEntity {
    val duration = existing?.durationMs?.takeIf { it > 0L } ?: 0L
    return (existing ?: WatchProgressEntity(
        videoId = episode.videoId,
        title = episode.title,
        posterUrl = episode.posterUrl,
        positionMs = 0L,
        durationMs = 0L,
        updatedAt = now,
        playlistId = playlistId,
    )).copy(
        title = episode.title,
        posterUrl = episode.posterUrl ?: existing?.posterUrl,
        positionMs = duration,
        durationMs = duration,
        updatedAt = now,
        vodType = "episode",
        seriesId = seriesId ?: existing?.seriesId,
        seasonNumber = episode.seasonNumber,
        episodeNumber = episode.episodeNumber,
        isFinished = true,
    )
}

/** The row to go on from. A season marked as watched gives its episodes one time: the last of them counts. */
fun newestEpisodeRow(progress: List<WatchProgressEntity>): WatchProgressEntity? =
    progress.maxWithOrNull(compareBy({ it.updatedAt }, { it.seasonNumber }, { it.episodeNumber }))

/**
 * The newest [limit] of [rows] (newest first), counting only the newest finished episode of a
 * series. Marking a season as watched finishes every episode at once, which would otherwise fill
 * the window and push other titles out of Continue Watching.
 */
fun recentTitles(rows: List<WatchProgressEntity>, limit: Int): List<WatchProgressEntity> {
    val finishedSeries = HashSet<String>()
    return rows.asSequence()
        .filter { !it.isFinished || it.vodType != "episode" || it.seriesId == null || finishedSeries.add(it.seriesId) }
        .take(limit)
        .toList()
}

/** How many rows to read for [recentTitles], so several marked seasons still leave room. */
fun recentWindow(limit: Int): Int = limit + 300
