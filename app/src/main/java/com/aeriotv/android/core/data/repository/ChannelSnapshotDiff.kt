package com.aeriotv.android.core.data.repository

import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.data.db.dao.ChannelSnapshotDao
import com.aeriotv.android.core.data.db.dao.SnapshotPosition

/**
 * Stores a fetched channel list by writing only what differs from the stored one.
 *
 * Every refresh used to delete the playlist's rows and insert all of them again: 4.7 s for 7,799
 * channels on a 2017 Sony TV (2026-12-28), for a list that had not changed. The app looks channels
 * up by stream url, so a stored row and a fetched channel with the same url are the same row.
 */
internal object ChannelSnapshotDiff {
    /** Free positions left between two channels, so one added in between moves nobody else. */
    const val GAP = 1_000
    private const val PAGE = 1_000
    /** SQLite takes at most 999 values in one statement on older Android. */
    private const val IDS = 500
    private const val NONE = Int.MIN_VALUE

    /** Every stored field of every channel, in order. Reading the list back to compare it took 4.2 s on that TV. */
    fun fingerprint(channels: List<M3UChannel>): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        for (ch in channels) digest.update(ch.toCacheEntity("", 0, 0L).toString().toByteArray())
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** [print] tied to the rows the playlist has now, so it never speaks for rows that were deleted or replaced. */
    suspend fun stored(dao: ChannelSnapshotDao, key: String, print: String): String {
        val span = dao.spanKey(key)
        return "${span.size}:${span.minId}:${span.maxId}:$print"
    }

    data class Result(val added: Int, val removed: Int, val updated: Int, val moved: Int, val unchanged: Int)

    /**
     * Runs inside the caller's transaction: a reader never sees half of it, and a failure leaves
     * the stored list as it was. [channels] must not hold a url twice. Rows are read and written in
     * pages, so a list of 100,000 channels is never in memory a second time (GH #31).
     */
    suspend fun save(dao: ChannelSnapshotDao, key: String, channels: List<M3UChannel>, now: Long): Result {
        val indexByUrl = HashMap<String, Int>(channels.size * 2)
        channels.forEachIndexed { i, ch -> indexByUrl[ch.url] = i }
        val ids = LongArray(channels.size)
        val stored = IntArray(channels.size) { NONE }
        val differs = BooleanArray(channels.size)
        val gone = ArrayList<Long>()
        var after = Long.MIN_VALUE
        while (true) {
            val page = dao.pageKey(key, after, PAGE)
            for (row in page) {
                val i = indexByUrl[row.url]
                if (i == null || stored[i] != NONE) { gone += row.id; continue }
                ids[i] = row.id
                stored[i] = row.position
                differs[i] = channels[i].toCacheEntity(key, row.position, row.fetchedAt, row.id) != row
            }
            if (page.size < PAGE) break
            after = page.last().id
        }

        val positions = positions(stored)
        gone.chunked(IDS).forEach { dao.deleteIds(it) }
        var added = 0; var updated = 0; var moved = 0
        for (range in channels.indices.chunked(PAGE)) {
            val fresh = range.filter { stored[it] == NONE }
            if (fresh.isNotEmpty()) dao.insertAll(fresh.map { channels[it].toCacheEntity(key, positions[it], now) })
            val changed = range.filter { differs[it] }
            if (changed.isNotEmpty()) dao.updateAll(changed.map { channels[it].toCacheEntity(key, positions[it], now, ids[it]) })
            val shifted = range.filter { stored[it] != NONE && !differs[it] && stored[it] != positions[it] }
            if (shifted.isNotEmpty()) dao.updatePositions(shifted.map { SnapshotPosition(ids[it], positions[it]) })
            added += fresh.size; updated += changed.size; moved += shifted.size
        }
        // The list is as fresh as this fetch, whether or not a row was written.
        dao.markFetchedKey(key, now)
        return Result(added, gone.size, updated, moved, channels.size - added - updated - moved)
    }

    /**
     * A strictly rising position for every channel, keeping as many [stored] ones ([NONE] for a new
     * channel) as possible: the longest run that is in order already stays, the others go into the
     * room between. Without enough room everything is numbered again, [GAP] apart. Rows stored
     * before there were gaps get there the first time a channel is added between them.
     */
    fun positions(stored: IntArray): IntArray {
        val out = IntArray(stored.size)
        val keep = longestRising(stored)
        var from = 0
        var below = -1L
        while (from < stored.size) {
            var to = from
            while (to < stored.size && !keep[to]) to++
            val count = to - from
            if (count > 0) {
                val above = if (to < stored.size) stored[to].toLong() else below + GAP.toLong() * (count + 1)
                val step = (above - below) / (count + 1)
                if (step < 1 || above > Int.MAX_VALUE) return renumbered(stored.size)
                for (k in 0 until count) out[from + k] = (below + step * (k + 1)).toInt()
            }
            if (to < stored.size) { out[to] = stored[to]; below = stored[to].toLong() }
            from = to + 1
        }
        return out
    }

    private fun renumbered(size: Int): IntArray {
        val gap = minOf(GAP, Int.MAX_VALUE / (size + 1))
        return IntArray(size) { (it + 1) * gap }
    }

    /** Which entries belong to the longest strictly rising run of the usable (not negative) ones. */
    private fun longestRising(values: IntArray): BooleanArray {
        val tails = IntArray(values.size)
        val previous = IntArray(values.size) { -1 }
        var length = 0
        for (i in values.indices) {
            if (values[i] < 0) continue
            var lo = 0
            var hi = length
            while (lo < hi) {
                val mid = (lo + hi) ushr 1
                if (values[tails[mid]] < values[i]) lo = mid + 1 else hi = mid
            }
            if (lo > 0) previous[i] = tails[lo - 1]
            tails[lo] = i
            if (lo == length) length++
        }
        val keep = BooleanArray(values.size)
        var i = if (length > 0) tails[length - 1] else -1
        while (i >= 0) { keep[i] = true; i = previous[i] }
        return keep
    }
}
