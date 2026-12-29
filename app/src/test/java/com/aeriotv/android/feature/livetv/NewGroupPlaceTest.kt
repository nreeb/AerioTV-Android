package com.aeriotv.android.feature.livetv

import com.aeriotv.android.feature.playlist.PlaylistViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Manual order: where a group goes that the saved order does not name. */
class NewGroupPlaceTest {
    private val all = PlaylistViewModel.ALL_GROUPS

    private fun manual(live: List<String>, saved: List<String>, similar: Boolean = false) =
        orderGroups(live, GroupSortMode.Manual, saved, newBesideSimilar = similar)

    @Test fun aNewGroupGoesToTheBottomUnlessTheOptionIsOn() {
        val saved = listOf(all, "Hockey | NHL", "Hockey | OHL", "News")
        val live = listOf("Hockey | WHL", "Hockey | NHL", "Hockey | OHL", "News", "Kids")
        assertEquals(listOf(all, "Hockey | NHL", "Hockey | OHL", "News", "Hockey | WHL", "Kids"), manual(live, saved))
        assertEquals(
            listOf(all, "Hockey | NHL", "Hockey | OHL", "Hockey | WHL", "News", "Kids"),
            manual(live, saved, similar = true),
        )
    }

    @Test fun aNewGroupFindsSimilarOnesThatHaveNoChannelsToday() {
        assertEquals(
            listOf(all, "Hockey | AHL", "Hockey | WHL", "News"),
            manual(listOf("News", "Hockey | AHL", "Hockey | WHL"), listOf(all, "Hockey | NHL", "News"), similar = true),
        )
    }

    @Test fun theOptionChangesNothingInTheOtherOrders() {
        val live = listOf("News", "Hockey | WHL", "Hockey | NHL")
        assertEquals(listOf(all) + live, orderGroups(live, GroupSortMode.Default, emptyList(), newBesideSimilar = true))
    }

    @Test fun namesAreSimilarByTheirStart() {
        assertEquals("hockey", groupFamily("Hockey | AHL"))
        assertEquals("us", groupFamily("|US| Sports"))
        assertEquals("us", groupFamily("us: News"))
        assertNull(groupFamily("Movies"))
        assertNull(groupFamily(PlaylistViewModel.FAVORITES_GROUP))
    }
}
