package com.aeriotv.android.feature.ondemand

import com.aeriotv.android.core.data.db.entity.WatchProgressEntity
import com.aeriotv.android.core.network.DispatcharrVODEpisode
import com.aeriotv.android.feature.watchprogress.WatchProgressViewModel.SeasonEpisode

/** The rules behind "Mark Season 1 as Watched" and "Mark Season 1 as Unwatched". */
object SeasonMarking {
    /** Unwatched is offered only once every episode is watched; a part-watched season can be finished. */
    fun allWatched(episodes: List<DispatcharrVODEpisode>, progress: Map<String, WatchProgressEntity>): Boolean =
        episodes.isNotEmpty() && episodes.all { progress[it.uuid]?.isFinished == true }

    fun label(season: Int, allWatched: Boolean): String =
        "Mark Season $season as " + if (allWatched) "Unwatched" else "Watched"

    fun episodes(episodes: List<DispatcharrVODEpisode>, progress: Map<String, WatchProgressEntity>): List<SeasonEpisode> =
        episodes.map {
            SeasonEpisode(
                videoId = it.uuid,
                title = it.displayName,
                posterUrl = it.stillImageUrl,
                seasonNumber = it.seasonNumber ?: 0,
                episodeNumber = it.episodeNumber ?: 0,
                watched = progress[it.uuid]?.isFinished == true,
            )
        }
}
