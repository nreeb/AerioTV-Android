package com.aeriotv.android.feature.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class VisibleTabsDiscoverTest {
    @Test
    fun noDiscoverTabUntilARequestServerIsSetUp() {
        val tabs = visibleTabs(splitVod = true, hasMovies = true, hasSeries = true)
        assertFalse(AppTab.Discover in tabs)
    }

    @Test
    fun discoverSitsAfterTvShowsAndBeforeSettings() {
        val tabs = visibleTabs(splitVod = true, hasMovies = true, hasSeries = true, hasDiscover = true)
        assertEquals(
            listOf(AppTab.LiveTV, AppTab.Movies, AppTab.TVShows, AppTab.Discover, AppTab.Settings),
            tabs,
        )
    }

    @Test
    fun discoverShowsWithoutAnyPlaylistVideo() {
        val tabs = visibleTabs(splitVod = true, hasMovies = false, hasSeries = false, hasDiscover = true)
        assertEquals(listOf(AppTab.LiveTV, AppTab.Discover, AppTab.Settings), tabs)
    }
}
