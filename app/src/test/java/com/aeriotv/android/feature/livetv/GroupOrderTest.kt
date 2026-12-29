package com.aeriotv.android.feature.livetv

import com.aeriotv.android.feature.playlist.PlaylistViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

/** Manual order with groups that come and go, such as a day's sports leagues. */
class GroupOrderTest {
    private val all = PlaylistViewModel.ALL_GROUPS

    private fun manual(live: List<String>, saved: List<String>) =
        orderGroups(live, GroupSortMode.Manual, saved)

    @Test fun aGroupWithoutChannelsReturnsToItsPlaceAfterTheOrderWasSavedWithoutIt() {
        val saved = listOf(all, "Hockey | NHL", "Hockey | AHL", "News", "Movies")
        val shown = manual(listOf("Movies", "News", "Hockey | NHL"), saved)
        assertEquals(listOf(all, "Hockey | NHL", "News", "Movies"), shown)

        val kept = keepAbsentGroups(saved, listOf(all, "Hockey | NHL", "Movies", "News"))
        assertEquals(
            listOf(all, "Hockey | NHL", "Hockey | AHL", "Movies", "News"),
            manual(listOf("Movies", "News", "Hockey | NHL", "Hockey | AHL"), kept),
        )
    }

    @Test fun absentGroupsFollowTheGroupTheyWereBehind() {
        assertEquals(
            listOf("C", "A", "x", "y"),
            keepAbsentGroups(saved = listOf("A", "x", "y", "C"), order = listOf("C", "A")),
        )
    }

    @Test fun anAbsentGroupThatWasFirstStaysFirst() {
        assertEquals(listOf("x", "B", "A"), keepAbsentGroups(listOf("x", "A", "B"), listOf("B", "A")))
    }

    @Test fun theFirstSaveIsStoredAsItIs() {
        assertEquals(listOf("B", "A"), keepAbsentGroups(emptyList(), listOf("B", "A")))
    }

    @Test fun pastTheLimitOnlyAbsentGroupsAreDropped() {
        assertEquals(listOf("A", "x", "B"), keepAbsentGroups(listOf("A", "x", "B", "y", "z"), listOf("A", "B"), limit = 3))
        assertEquals(listOf("A", "B"), keepAbsentGroups(listOf("A", "x", "B"), listOf("A", "B"), limit = 1))
    }
}
