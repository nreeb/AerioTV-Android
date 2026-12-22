package com.aeriotv.android.feature.livetv

import com.aeriotv.android.core.data.ChannelCollection
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.feature.playlist.PlaylistViewModel
import com.aeriotv.android.feature.playlist.SortMode
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The cold launch reads programmes for the rows the guide draws first. Each case checks the
 * head of the order against [computeDisplayChannels] with the guide's own arguments, and that
 * every other channel still follows once.
 */
class GuideFirstRowsTest {
    private fun ch(num: String, group: String, name: String = "Ch $num") = M3UChannel(
        id = "id-$num", name = name, url = "http://x/$num", channelNumber = num, groupTitle = group,
    )

    // Saved out of number order, as a provider sends them.
    private val kids200 = ch("200", "Kids")
    private val sports103 = ch("103", "Sports")
    private val news10 = ch("10", "News")
    private val sports7 = ch("7", "Sports")
    private val adult900 = ch("900", "Adult")
    private val news11 = ch("11", "News", name = "Alpha News")
    private val channels = listOf(kids200, sports103, news10, sports7, adult900, news11)

    private fun ids(list: List<M3UChannel>) = list.map { it.id }

    @Test
    fun `All with number sort starts in number order, not playlist order`() {
        val r = GuideFirstRows.order(channels, PlaylistViewModel.ALL_GROUPS, GuideFirstRows.Settings(recentGroupVisible = true))
        assertEquals(ids(listOf(sports7, news10, news11, sports103, kids200, adult900)), ids(r))
        assertEquals(
            computeDisplayChannels(
                channels, PlaylistViewModel.ALL_GROUPS, "", SortMode.ByNumber,
                listOf("Kids", "Sports", "News", "Adult"), GroupSortMode.Default, emptySet(), emptySet(), emptyList(),
            ),
            r,
        )
    }

    @Test
    fun `All with name sort follows the names`() {
        val r = GuideFirstRows.order(
            channels, PlaylistViewModel.ALL_GROUPS, GuideFirstRows.Settings(sortMode = SortMode.ByName),
        )
        assertEquals("id-11", r.first().id) // "Alpha News"
        assertEquals(channels.size, r.size)
    }

    @Test
    fun `a named group saved in another case comes first`() {
        val r = GuideFirstRows.order(channels, "sports", GuideFirstRows.Settings())
        assertEquals(ids(listOf(sports7, sports103)), ids(r.take(2)))
        // Then every other channel once, in list order.
        assertEquals(ids(listOf(kids200, news10, adult900, news11)), ids(r.drop(2)))
    }

    @Test
    fun `Favorites come first in the chosen sort`() {
        val r = GuideFirstRows.order(
            channels, PlaylistViewModel.FAVORITES_GROUP,
            GuideFirstRows.Settings(favoriteIds = setOf("id-200", "id-10")),
        )
        assertEquals(ids(listOf(news10, kids200)), ids(r.take(2)))
        assertEquals(channels.size, r.size)
        assertEquals(channels.size, r.map { it.id }.toSet().size)
    }

    @Test
    fun `hidden groups are not first in All and follow at the end`() {
        val r = GuideFirstRows.order(
            channels, PlaylistViewModel.ALL_GROUPS, GuideFirstRows.Settings(hiddenGroups = setOf("Adult", "Sports")),
        )
        assertEquals(ids(listOf(news10, news11, kids200)), ids(r.take(3)))
        assertEquals(ids(listOf(sports103, sports7, adult900)), ids(r.drop(3)))
    }

    @Test
    fun `a hidden group that is selected still shows its own rows first`() {
        val r = GuideFirstRows.order(channels, "Adult", GuideFirstRows.Settings(hiddenGroups = setOf("Adult")))
        assertEquals("id-900", r.first().id)
    }

    @Test
    fun `Recently Watched keeps the watched order`() {
        val r = GuideFirstRows.order(
            channels, PlaylistViewModel.RECENT_GROUP,
            GuideFirstRows.Settings(recentGroupVisible = true, recentIds = listOf("id-900", "id-7", "gone")),
        )
        assertEquals(ids(listOf(adult900, sports7)), ids(r.take(2)))
    }

    @Test
    fun `a collection's members come first`() {
        val c = ChannelCollection(id = "c1", name = "Mine", memberIds = listOf("id-103", "id-11"))
        val r = GuideFirstRows.order(
            channels, ChannelCollection.token("c1"), GuideFirstRows.Settings(collections = listOf(c)),
        )
        assertEquals(ids(listOf(news11, sports103)), ids(r.take(2)))
    }

    @Test
    fun `no rows from the settings falls back to the published order, then the list`() {
        val settings = GuideFirstRows.Settings()
        val published = GuideFirstRows.order(channels, "No Such Group", settings, published = listOf("id-10", "gone", "id-900"))
        assertEquals(ids(listOf(news10, adult900)), ids(published.take(2)))
        assertEquals(channels.size, published.size)
        assertEquals(ids(channels), ids(GuideFirstRows.order(channels, "No Such Group", settings)))
    }

    @Test
    fun `a repeated id is kept once`() {
        val twice = channels + ch("10", "News").copy(url = "http://x/other")
        val r = GuideFirstRows.order(twice, PlaylistViewModel.ALL_GROUPS, GuideFirstRows.Settings())
        assertEquals(r.size, r.map { it.id }.toSet().size)
        assertEquals(channels.size, r.size)
    }

    @Test
    fun `an empty list stays empty`() {
        assertEquals(emptyList<M3UChannel>(), GuideFirstRows.order(emptyList(), PlaylistViewModel.ALL_GROUPS, GuideFirstRows.Settings()))
    }
}
