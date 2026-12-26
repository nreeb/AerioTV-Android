package com.aeriotv.android.feature.watchprogress

import com.aeriotv.android.core.data.db.entity.WatchProgressEntity
import com.aeriotv.android.core.network.DispatcharrVODEpisode
import com.aeriotv.android.feature.ondemand.SeasonMarking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The rules behind marking a whole season. */
class SeasonWatchedTest {
    private fun row(id: String, at: Long, finished: Boolean, episode: Int, series: String? = "77", season: Int = 1) =
        WatchProgressEntity(
            id, "T", null, 5, 100, at, vodType = if (series == null) "movie" else "episode", seriesId = series,
            seasonNumber = season, episodeNumber = episode, isFinished = finished,
        )

    private fun episode(n: Int) = DispatcharrVODEpisode(id = n, uuid = "ep-$n", seasonNumber = 1, episodeNumber = n)

    @Test fun aMarkedEpisodeIsFinishedAndKeepsWhatWasKnown() {
        val old = row("ep-2", at = 20, finished = false, episode = 2).copy(playlistId = "p1", posterUrl = "old")
        val marked = finishedRow(SeasonEpisode("ep-2", "E2", null, 1, 2, false), "77", old, "p2", now = 99)
        assertTrue(marked.isFinished)
        assertEquals(listOf(100L, 100L, 99L), listOf(marked.positionMs, marked.durationMs, marked.updatedAt))
        assertEquals(listOf("p1", "old", "77"), listOf(marked.playlistId, marked.posterUrl, marked.seriesId))
        val fresh = finishedRow(SeasonEpisode("ep-3", "E3", null, 1, 3, false), "77", null, "p2", now = 99)
        assertEquals(listOf("p2", "episode", "77"), listOf(fresh.playlistId, fresh.vodType, fresh.seriesId))
        assertTrue(fresh.isFinished)
    }

    @Test fun theLastEpisodeOfAMarkedSeasonIsTheOneToGoOnFrom() {
        val season = listOf(2, 3, 1).map { row("ep-$it", 100, true, it) }
        assertEquals("ep-3", newestEpisodeRow(season)?.videoId)
        assertEquals("later", newestEpisodeRow(season + row("later", 101, false, 1))?.videoId)
        assertEquals(null, newestEpisodeRow(emptyList()))
    }

    @Test fun aMarkedSeasonDoesNotPushOthersOutOfRecents() {
        val season = (1..60).map { row("ep-$it", 100, true, it) }
        val rows = season + row("m", 50, false, 0, series = null) + row("other", 40, false, 1, series = "78")
        assertEquals(listOf("ep-1", "m", "other"), recentTitles(rows, 30).map { it.videoId })
        assertEquals(listOf("ep-1", "m"), recentTitles(rows, 2).map { it.videoId })
    }

    @Test fun unwatchedIsOfferedOnlyForAFullyWatchedSeason() {
        val episodes = listOf(episode(1), episode(2))
        val one = mapOf("ep-1" to row("ep-1", 1, true, 1))
        assertFalse(SeasonMarking.allWatched(episodes, one))
        assertTrue(SeasonMarking.allWatched(episodes, one + ("ep-2" to row("ep-2", 1, true, 2))))
        assertFalse(SeasonMarking.allWatched(emptyList(), one))
        assertEquals(listOf(true, false), SeasonMarking.episodes(episodes, one).map { it.watched })
        assertEquals("Mark Season 2 as Watched", SeasonMarking.label(2, false))
        assertEquals("Mark Season 2 as Unwatched", SeasonMarking.label(2, true))
    }
}
