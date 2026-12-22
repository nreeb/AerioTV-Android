package com.aeriotv.android.feature.livetv

import com.aeriotv.android.core.data.ChannelCollection
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.feature.playlist.PlaylistViewModel
import com.aeriotv.android.feature.playlist.SortMode

/**
 * The order the cold launch reads guide programmes in: the rows the guide will draw first, then
 * every other channel.
 *
 * The first rows read must be the first rows shown, so the order comes from
 * [computeDisplayChannels], the function the guide itself sorts and filters with, given the same
 * settings. It used to come from the order the guide last published (empty on a cold launch, the
 * guide has not composed yet), else from the channels whose group title equalled the selected
 * group exactly: empty for All, Favorites, Recently Watched and collections, and for a group
 * saved in another case. On those the first 60 channels read were the first 60 of the playlist,
 * which the guide may not show first, or at all.
 */
internal object GuideFirstRows {
    /** What the guide's order depends on besides the channel list and the selected group. */
    class Settings(
        val sortMode: SortMode = SortMode.ByNumber,
        /** Hidden groups as stored, without the Recently Watched token. */
        val hiddenGroups: Set<String> = emptySet(),
        /** Recently Watched is hidden until the person shows it; the guide folds that in. */
        val recentGroupVisible: Boolean = false,
        val favoriteIds: Set<String> = emptySet(),
        val collections: List<ChannelCollection> = emptyList(),
        /** Recently watched channel ids, most recent first. */
        val recentIds: List<String> = emptyList(),
    )

    /**
     * [channels] with the guide's rows for [selectedGroup] first, in the guide's order, then the
     * rest in list order. [published] is the order the guide last published, used only when the
     * settings give no rows (a selection the guide is about to move away from). Each channel id
     * appears once. Not for the main thread: it sorts the whole list.
     */
    fun order(
        channels: List<M3UChannel>,
        selectedGroup: String,
        settings: Settings,
        published: List<String> = emptyList(),
    ): List<M3UChannel> {
        if (channels.isEmpty()) return channels
        val hidden = if (settings.recentGroupVisible) settings.hiddenGroups
        else settings.hiddenGroups + PlaylistViewModel.RECENT_GROUP
        // Only asked whether the selection is a real group's name (a group literally called
        // "collection:x"), so the provider's titles are all it needs.
        val groupNames = channels.mapTo(LinkedHashSet()) { it.groupTitle }.filter { it.isNotBlank() }
        var first = computeDisplayChannels(
            channels, selectedGroup, "", settings.sortMode, groupNames, GroupSortMode.Default,
            hidden, settings.favoriteIds, settings.collections, settings.recentIds,
        )
        if (first.isEmpty() && published.isNotEmpty()) {
            val byId = HashMap<String, M3UChannel>(channels.size * 2)
            for (c in channels) byId.putIfAbsent(c.id, c)
            first = published.mapNotNull(byId::get)
        }
        if (first.isEmpty()) return channels.distinctBy { it.id }
        val seen = HashSet<String>(channels.size * 2)
        val out = ArrayList<M3UChannel>(channels.size)
        for (c in first) if (seen.add(c.id)) out += c
        for (c in channels) if (seen.add(c.id)) out += c
        return out
    }
}
