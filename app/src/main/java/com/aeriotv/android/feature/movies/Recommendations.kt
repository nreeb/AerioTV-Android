package com.aeriotv.android.feature.movies

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

/**
 * "Recommended for You": a small on-device scorer. No network, no account
 * data and nothing leaves the device; it only re-ranks titles already in the
 * loaded catalog by how much they overlap with what this profile watched.
 *
 * The same rules run on Apple (Recommendations.swift) and Roku (vodRecoRank), so a
 * change here needs the same change there.
 */
data class RecoTitle(
    /** Library key ("m:<uuid>" / "s:<id>"). */
    val key: String,
    /** Lower-cased genre and category tokens. */
    val tags: Set<String>,
    val year: Int?,
    /** 0..10 provider rating, null when unknown. */
    val rating: Double?,
)

/** One thing the viewer did, already reduced to a weight. */
data class RecoSignal(val title: RecoTitle, val weight: Double, val ageDays: Double)

object Recommendations {
    /** Fewer signals than this and the row stays hidden: too little to go on. */
    const val MIN_SIGNALS = 3
    const val DEFAULT_LIMIT = 20
    private const val HALF_LIFE_DAYS = 60.0
    private const val MAX_PER_TAG_SHARE = 0.6

    /** Weight of a watch: finished counts most, a barely-started title little. */
    fun watchWeight(positionMs: Long, durationMs: Long, finished: Boolean): Double {
        if (finished) return 1.0
        if (durationMs <= 0L) return 0.0
        val f = positionMs.toDouble() / durationMs.toDouble()
        return when {
            f >= 0.5 -> 0.8
            f >= 0.1 -> 0.4
            else -> 0.0
        }
    }

    const val FAVORITE_WEIGHT = 1.0
    const val WATCHLIST_WEIGHT = 0.3

    /** "Action, Sci-Fi / Thriller | EN" -> {action, sci-fi, thriller, en}. */
    fun tokens(vararg raw: String?): Set<String> {
        val out = linkedSetOf<String>()
        for (r in raw) {
            if (r.isNullOrBlank()) continue
            for (part in r.split(',', '/', '|', ';', '&')) {
                val t = part.trim().lowercase()
                if (t.length in 2..40) out += t
            }
        }
        return out
    }

    /**
     * Ranks [candidates] best first. A candidate that is in [exclude]
     * (watched, in progress, hidden, saved) never appears. Returns an empty
     * list while there are fewer than [MIN_SIGNALS] usable signals.
     */
    fun rank(
        signals: List<RecoSignal>,
        candidates: List<RecoTitle>,
        exclude: Set<String>,
        limit: Int = DEFAULT_LIMIT,
    ): List<RecoTitle> {
        val usable = signals.filter { it.weight > 0.0 && it.title.tags.isNotEmpty() }
        if (usable.size < MIN_SIGNALS) return emptyList()

        val tagWeight = HashMap<String, Double>()
        val decadeWeight = HashMap<Int, Double>()
        var total = 0.0
        for (s in usable) {
            val w = s.weight * exp(-ln(2.0) * max(0.0, s.ageDays) / HALF_LIFE_DAYS)
            total += w
            for (t in s.title.tags) tagWeight.merge(t, w, Double::plus)
            s.title.year?.let { decadeWeight.merge(it / 10, w, Double::plus) }
        }
        if (total <= 0.0) return emptyList()

        data class Scored(val t: RecoTitle, val score: Double, val lead: String?)
        val scored = candidates.asSequence()
            .filter { it.key !in exclude && it.tags.isNotEmpty() }
            .mapNotNull { c ->
                var best = 0.0
                var lead: String? = null
                var sum = 0.0
                for (t in c.tags) {
                    val w = tagWeight[t] ?: continue
                    sum += w
                    if (w > best) { best = w; lead = t }
                }
                if (sum <= 0.0) return@mapNotNull null
                // sqrt: a title with many tags must not beat a tight match.
                var score = sum / total / sqrt(c.tags.size.toDouble())
                c.year?.let { y -> score += 0.15 * (decadeWeight[y / 10] ?: 0.0) / total }
                c.rating?.takeIf { it > 0.0 }?.let { score += 0.2 * (it.coerceAtMost(10.0) / 10.0) * score }
                Scored(c, score, lead)
            }
            .sortedWith(compareByDescending<Scored> { it.score }.thenBy { it.t.key })
            .toList()

        // Diversity: no single tag may own more than 60 % of the row.
        val cap = max(1, (limit * MAX_PER_TAG_SHARE).toInt())
        val perTag = HashMap<String, Int>()
        val out = ArrayList<RecoTitle>(limit)
        for (s in scored) {
            val lead = s.lead ?: continue
            val n = perTag[lead] ?: 0
            if (n >= cap) continue
            perTag[lead] = n + 1
            out += s.t
            if (out.size >= limit) break
        }
        return out
    }
}
