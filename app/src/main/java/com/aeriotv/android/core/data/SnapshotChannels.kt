package com.aeriotv.android.core.data

import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import com.aeriotv.android.core.data.repository.toChannel

/**
 * The cached channel snapshot as the launch paint needs it: the channel list and the newest
 * fetch time, from ONE pass over the rows already read.
 *
 * The launch used to ask the database for `MAX(fetchedAt)` in a query of its own, a second walk
 * of the same wide rows, ahead of the cached paint (0.4 to 1.3 s on a Chromecast HD with 7,799
 * channels, 2026-12-22). That number only feeds the refresh decision made after the paint, and
 * every row read for the paint carries it.
 */
object SnapshotChannels {
    class Read(
        /** The snapshot's channels in saved order, exact-duplicate stream urls dropped (first kept). */
        val channels: List<M3UChannel>,
        /** `MAX(fetchedAt)` over EVERY row read, duplicates included; null when there are no rows. */
        val newestFetchedAt: Long?,
    )

    fun read(rows: List<ChannelSnapshotEntity>): Read {
        if (rows.isEmpty()) return Read(emptyList(), null)
        val seen = HashSet<String>(rows.size * 2)
        val out = ArrayList<M3UChannel>(rows.size)
        var newest = Long.MIN_VALUE
        for (row in rows) {
            if (row.fetchedAt > newest) newest = row.fetchedAt
            // The Live TV lists are keyed by url: an exact duplicate must never reach them.
            // Channels that share a tvg-id but not a url are distinct streams and stay.
            if (seen.add(row.url)) out += row.toChannel()
        }
        return Read(out, newest)
    }
}
