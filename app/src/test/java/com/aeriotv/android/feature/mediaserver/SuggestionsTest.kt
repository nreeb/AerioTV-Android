package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrParser
import com.aeriotv.android.core.media.seerr.SeerrStatus
import com.aeriotv.android.core.media.seerr.SeerrTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SuggestionsTest {
    private fun title(id: Int, status: SeerrStatus = SeerrStatus.UNKNOWN) = SeerrTitle(
        tmdbId = id, isMovie = true, title = "T$id", year = null, overview = null,
        posterPath = null, status = status, download = null,
    )

    @Test fun titlesNamedByMoreListsComeFirstAndOwnedOrBlockedOnesAreLeftOut() {
        val ranked = Suggestions.rank(
            listOf(
                listOf(title(1), title(2), title(3)),
                listOf(title(4, SeerrStatus.BLOCKLISTED), title(3), title(5)),
            ),
            owned = setOf(2),
            max = 10,
        )
        assertEquals(listOf(3, 1, 5), ranked.map { it.tmdbId })
    }

    @Test fun rowsMixOrFollow() {
        assertEquals(listOf("a", "x", "b", "c"), Suggestions.alternate(listOf("a", "b", "c"), listOf("x")))
        assertEquals(listOf("a", "x", "y"), Suggestions.after(listOf("a"), listOf("x", "y")).toList())
    }

    @Test fun aKeywordIsTakenOnlyByItsExactName() {
        val body = """{"results":[{"id":1,"name":"easter island"},{"id":2,"name":"Easter"}]}"""
        assertEquals(2, SeerrParser.keywordId(body, "easter"))
        assertNull(SeerrParser.keywordId(body, "christmas"))
    }
}
