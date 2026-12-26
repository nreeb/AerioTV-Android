package com.aeriotv.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRouteTest {

    @Test
    fun `a title page keeps the search it was opened from`() {
        assertFalse(Routes.closesSearch(Routes.MOVIE_DETAIL))
        assertFalse(Routes.closesSearch(Routes.SERIES_DETAIL))
    }

    @Test
    fun `every fullscreen player closes an open search`() {
        listOf(Routes.PLAYER, Routes.VOD_PLAYER, Routes.VOD_EPISODE_PLAYER, Routes.MULTIVIEW, Routes.RECORDING_PLAYER)
            .forEach { assertTrue(it, Routes.closesSearch(it)) }
    }

    @Test
    fun `the main tabs and an unknown place leave the search alone`() {
        assertFalse(Routes.closesSearch(Routes.MAIN))
        assertFalse(Routes.closesSearch(null))
    }

    @Test
    fun `media server and request pages keep the search too`() {
        listOf("media/plex", "media/plex/item/{key}", "media/seerr/movie/{id}")
            .forEach { assertFalse(it, Routes.closesSearch(it)) }
        assertTrue(Routes.closesSearch("media/plex/play/{key}"))
    }
}
