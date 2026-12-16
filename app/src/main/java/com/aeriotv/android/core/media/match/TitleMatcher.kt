package com.aeriotv.android.core.media.match

/** A title from either side. [cleanTitle] is the folded name both sides are compared by. */
data class MatchTitle(val id: String, val tmdbId: String?, val cleanTitle: String, val year: Int?)

/** Which playlist rows are the same title as a server item, and which server items stand alone. */
data class MatchResult(
    /** Playlist item key to server item id. */
    val links: Map<String, String>,
    /** Server items the playlist does not have, one per title. */
    val serverOnly: List<String>,
)

/**
 * Pairs server titles with playlist titles. A wrong pair would play a different film, so anything
 * ambiguous stays unpaired and simply shows twice.
 */
object TitleMatcher {
    fun match(server: List<MatchTitle>, playlist: List<MatchTitle>): MatchResult {
        // The same film in two server libraries is one title.
        val unique = server.distinctBy { it.tmdbId ?: "id:${it.id}" }
        val byTmdb = unique.filter { it.tmdbId != null }.associateBy { it.tmdbId }
        val links = LinkedHashMap<String, String>()
        for (row in playlist) {
            val hit = byTmdb[row.tmdbId ?: continue] ?: continue
            links[row.id] = hit.id
        }
        // Title and year, and only one row to one item. A playlist row with an id is held to the same
        // rule, but only against server items that carry no id of their own: an item with a different
        // id is a different film, while one with none (an agent that gave no TMDB match) may be the
        // same film the playlist knows by id.
        val serverByName = unique.filter { it.year != null && it.cleanTitle.isNotEmpty() }
            .groupBy { it.cleanTitle to it.year }
        playlist.filter { it.id !in links && it.year != null }
            .groupBy { it.cleanTitle to it.year }
            .forEach { (name, rows) ->
                val candidates = serverByName[name].orEmpty()
                val row = rows.singleOrNull() ?: return@forEach
                val item = (if (row.tmdbId == null) candidates else candidates.filter { it.tmdbId == null })
                    .singleOrNull() ?: return@forEach
                // The one candidate must not be the only one for another title too.
                if (row.tmdbId != null && candidates.size != 1) return@forEach
                links[row.id] = item.id
            }
        val linked = links.values.toHashSet()
        return MatchResult(links, unique.map { it.id }.filterNot { it in linked })
    }
}
