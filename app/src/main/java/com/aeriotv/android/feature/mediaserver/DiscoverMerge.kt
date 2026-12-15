package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrTitle

/** Title of the one row that holds the request server's trending, popular and upcoming lists. */
const val DISCOVER_ROW_TITLE = "Discover"

/**
 * Joins the lists, in the order given, into one row so the library grid is not pushed down by
 * three. A title in more than one list shows once, at its first place. Null when nothing is left.
 */
fun mergeDiscover(lists: List<List<SeerrTitle>>, movies: Boolean): DiscoverRow? {
    val items = lists.flatten().filter { it.isMovie == movies }.distinctBy { it.tmdbId }
    return if (items.isEmpty()) null else DiscoverRow(DISCOVER_ROW_TITLE, items)
}
