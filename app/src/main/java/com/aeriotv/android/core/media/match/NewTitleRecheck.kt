package com.aeriotv.android.core.media.match

/**
 * A title the media server just got may be one the playlist has, saved before the playlist knew
 * its TMDB id or year, so the match shows it twice. The newest server-only titles are looked up in
 * the playlist again, one search each, so a request that arrives on the server joins its playlist
 * copy right away instead of after the next full catalog refresh.
 */
object NewTitleRecheck {
    /** At most this many lookups per library sync. */
    const val LIMIT = 10

    /**
     * Which server-only items to look up: newest first (Plex numbers items in the order they were
     * added), skipping ones already looked up, at most [limit].
     */
    fun pick(serverOnly: List<String>, checked: Set<String>, limit: Int = LIMIT): List<String> =
        serverOnly.filterNot { it in checked }
            .sortedByDescending { it.toLongOrNull() ?: Long.MIN_VALUE }
            .take(limit)

    /** The playlist rows among [live] that are the same title as [server], by the match's own rules. */
    fun sameTitle(server: MatchTitle, live: List<MatchTitle>): List<MatchTitle> {
        val linked = TitleMatcher.match(listOf(server), live).links.keys
        return live.filter { it.id in linked }
    }
}
