package com.aeriotv.android.core.media.plex

import androidx.media3.common.PlaybackException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlexPlaybackTest {
    private val cannotDecode = PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED

    @Test fun aFormatThisDeviceCannotPlayAsksPlexForAPlayableCopy() {
        assertEquals(PlexFix.UseTranscode, PlexPlayback.fixFor(cannotDecode, 0, PlexRoute.LOCAL, false))
        assertEquals(
            PlexFix.UseTranscode,
            PlexPlayback.fixFor(PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED, 0, PlexRoute.REMOTE, false),
        )
    }

    @Test fun theCopyIsAskedForOnlyOnce() {
        assertNull(PlexPlayback.fixFor(cannotDecode, 0, PlexRoute.LOCAL, true))
    }

    @Test fun aNetworkFailureIsNotAFormatProblem() {
        assertNull(PlexPlayback.fixFor(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED, 0, PlexRoute.LOCAL, false))
        assertNull(PlexPlayback.fixFor(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, 500, PlexRoute.LOCAL, false))
    }

    @Test fun aRefusalAwayFromHomeNamesThePass() {
        val fix = PlexPlayback.fixFor(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, 403, PlexRoute.REMOTE, false) as PlexFix.Explain
        assertTrue(fix.text.contains("Remote Watch Pass"))
        val relay = PlexPlayback.fixFor(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, 401, PlexRoute.RELAY, true) as PlexFix.Explain
        assertTrue(relay.text.contains("away from home"))
    }

    @Test fun aRefusalAtHomeDoesNotBlameTheNetwork() {
        val fix = PlexPlayback.fixFor(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, 403, PlexRoute.LOCAL, false) as PlexFix.Explain
        assertTrue(!fix.text.contains("away from home"))
    }

    private fun ep(season: Int, number: Int, offset: Long = 0, views: Int = 0, last: Long = 0) = PlexItem(
        ratingKey = "$season$number", type = PlexItemType.EPISODE, title = "t", year = null, thumb = null, summary = null,
        partKey = "/p", season = season, episode = number, viewOffsetMs = offset, viewCount = views, lastViewedAt = last,
    )

    @Test fun aNewShowStartsAtTheFirstEpisode() {
        val (episode, resuming) = PlexNextEpisode.pick(listOf(ep(1, 2), ep(1, 1), ep(2, 1)))!!
        assertEquals("11", episode.ratingKey)
        assertEquals(false, resuming)
    }

    @Test fun aShowContinuesAfterTheLastWatchedEpisode() {
        val (episode, _) = PlexNextEpisode.pick(listOf(ep(1, 1, views = 1), ep(1, 2, views = 1), ep(1, 3), ep(1, 4)))!!
        assertEquals("13", episode.ratingKey)
    }

    @Test fun anEpisodePartWayThroughWinsAndResumes() {
        val (episode, resuming) = PlexNextEpisode.pick(
            listOf(ep(1, 1, views = 1), ep(1, 2, offset = 500, last = 10), ep(1, 3, offset = 900, last = 20)),
        )!!
        assertEquals("13", episode.ratingKey)
        assertEquals(true, resuming)
    }

    @Test fun aFinishedShowStartsOverAndNoEpisodesGivesNothing() {
        assertEquals("11", PlexNextEpisode.pick(listOf(ep(1, 1, views = 1), ep(1, 2, views = 1)))!!.first.ratingKey)
        assertNull(PlexNextEpisode.pick(emptyList()))
    }
}
