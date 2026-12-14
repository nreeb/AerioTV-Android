package com.aeriotv.android.feature.movies

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationsTest {
    private fun t(key: String, vararg tags: String, year: Int? = null, rating: Double? = null) =
        RecoTitle(key, tags.toSet(), year, rating)

    private fun sig(title: RecoTitle, w: Double = 1.0, age: Double = 0.0) = RecoSignal(title, w, age)

    private val watched = listOf(
        sig(t("m:a", "action", "thriller")),
        sig(t("m:b", "action", "sci-fi")),
        sig(t("m:c", "action")),
    )

    @Test fun hiddenBelowMinimumSignals() {
        val out = Recommendations.rank(watched.take(2), listOf(t("m:x", "action")), emptySet())
        assertTrue(out.isEmpty())
    }

    @Test fun ranksGenreOverlapAndExcludesWatched() {
        val cands = listOf(t("m:a", "action"), t("m:x", "action", "thriller"), t("m:y", "romance"), t("m:z", "sci-fi"))
        val out = Recommendations.rank(watched, cands, setOf("m:a")).map { it.key }
        assertEquals(listOf("m:x", "m:z"), out) // romance has no overlap, m:a is excluded
    }

    @Test fun tightMatchBeatsManyTagTitle() {
        val cands = listOf(t("m:wide", "action", "x1", "x2", "x3", "x4"), t("m:tight", "action"))
        assertEquals("m:tight", Recommendations.rank(watched, cands, emptySet()).first().key)
    }

    @Test fun recentWatchesOutweighOldOnes() {
        val sigs = listOf(
            sig(t("m:o1", "horror"), age = 400.0), sig(t("m:o2", "horror"), age = 400.0),
            sig(t("m:n1", "comedy"), age = 1.0), sig(t("m:n2", "comedy"), age = 1.0),
        )
        val out = Recommendations.rank(sigs, listOf(t("m:h", "horror"), t("m:c", "comedy")), emptySet())
        assertEquals("m:c", out.first().key)
    }

    @Test fun abandonedWatchCarriesNoWeight() {
        assertEquals(0.0, Recommendations.watchWeight(60_000, 7_200_000, false), 0.0)
        assertEquals(1.0, Recommendations.watchWeight(0, 0, true), 0.0)
        assertEquals(0.8, Recommendations.watchWeight(4_000_000, 7_200_000, false), 0.0)
    }

    @Test fun oneTagCannotFillTheRow() {
        val cands = (1..30).map { t("m:c$it", "action") }
        assertEquals(12, Recommendations.rank(watched, cands, emptySet(), limit = 20).size)
    }

    @Test fun tokensSplitAndFold() {
        assertEquals(setOf("action", "sci-fi", "thriller", "en"), Recommendations.tokens("Action, Sci-Fi / Thriller", "EN"))
    }
}
