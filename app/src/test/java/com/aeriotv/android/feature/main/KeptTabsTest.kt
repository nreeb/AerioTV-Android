package com.aeriotv.android.feature.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Back from the player builds the shown tab first and the hidden ones later, and forgets none of them. */
class KeptTabsTest {

    @Test
    fun onlyTheShownTabIsThereAtFirst() {
        val tabs = KeptTabs(listOf(AppTab.LiveTV, AppTab.Movies, AppTab.Settings))
        tabs.built.add(AppTab.LiveTV)
        assertEquals(listOf(AppTab.LiveTV), tabs.built.toList())
        assertEquals(AppTab.Movies, tabs.next())
        tabs.built.add(AppTab.Movies)
        assertEquals(AppTab.Settings, tabs.next())
        tabs.built.add(AppTab.Settings)
        assertNull(tabs.next())
    }

    @Test
    fun aTabTheUserOpensMeanwhileIsNotBuiltTwice() {
        val tabs = KeptTabs(listOf(AppTab.LiveTV, AppTab.Movies, AppTab.Settings))
        tabs.built.add(AppTab.LiveTV)
        tabs.built.add(AppTab.Movies)
        assertEquals(AppTab.Settings, tabs.next())
    }

    @Test
    fun anotherChannelBeforeTheyAreBackForgetsNone() {
        val tabs = KeptTabs(listOf(AppTab.LiveTV, AppTab.Movies, AppTab.Settings))
        tabs.built.add(AppTab.LiveTV)
        assertEquals(AppTab.Movies, tabs.next())
        assertEquals(listOf(AppTab.LiveTV, AppTab.Movies, AppTab.Settings), tabs.opened())
    }

    @Test
    fun hiddenTabsWaitUntilTheRemoteIsQuiet() {
        assertEquals(2_000L, KeptTabs.quietLeft(now = 10_000, arrivedAt = 10_000, lastKeyAt = 9_000))
        assertEquals(1_500L, KeptTabs.quietLeft(now = 13_000, arrivedAt = 10_000, lastKeyAt = 12_500))
        assertEquals(0L, KeptTabs.quietLeft(now = 14_500, arrivedAt = 10_000, lastKeyAt = 12_500))
    }
}
