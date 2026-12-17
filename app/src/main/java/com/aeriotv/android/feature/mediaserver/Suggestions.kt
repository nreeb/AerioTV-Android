package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle

/** Which request server titles join a row of library titles, and in what order. */
object Suggestions {
    /**
     * One list from several, best first: a title named by more of the lists ranks higher, then
     * the earlier it was named. Blocked titles and those the playlist has ([owned]) are left out.
     */
    fun rank(lists: List<List<SeerrTitle>>, owned: Set<Int>, max: Int): List<SeerrTitle> {
        val count = LinkedHashMap<Int, Int>()
        val first = HashMap<Int, SeerrTitle>()
        val depth = lists.maxOfOrNull { it.size } ?: 0
        // Across the lists a place at a time, so one long list does not fill the row.
        for (place in 0 until depth) {
            for (list in lists) {
                val title = list.getOrNull(place) ?: continue
                if (title.tmdbId in owned || title.status == SeerrStatus.BLOCKLISTED) continue
                first.putIfAbsent(title.tmdbId, title)
                count.merge(title.tmdbId, 1, Int::plus)
            }
        }
        return count.entries.sortedByDescending { it.value }.take(max).mapNotNull { first[it.key] }
    }

    /** [library] and [others] taken in turn, so both show from the start of the row. */
    fun <T> alternate(library: List<T>, others: List<T>): List<T> = buildList {
        for (i in 0 until maxOf(library.size, others.size)) {
            library.getOrNull(i)?.let(::add)
            others.getOrNull(i)?.let(::add)
        }
    }

    /** [library] followed by [others], without reading [library], which may be a long windowed list. */
    fun <T> after(library: List<T>, others: List<T>): List<T> =
        if (others.isEmpty()) library else object : AbstractList<T>() {
            override val size get() = library.size + others.size
            override fun get(index: Int): T = if (index < library.size) library[index] else others[index - library.size]
        }
}
