package com.aeriotv.android.feature.ondemand

import com.aeriotv.android.core.data.db.entity.WatchProgressEntity
import com.aeriotv.android.core.network.DispatcharrVODEpisode
import org.junit.Assert.assertEquals
import org.junit.Test

/** The episode the TV remote lands on when it goes down into a season. */
class UpNextIndexTest {
    private fun ep(n: Int) = DispatcharrVODEpisode(id = n, uuid = "e$n", seasonNumber = 1, episodeNumber = n)

    private fun row(n: Int, at: Long, finished: Boolean = true, position: Long = 0) = WatchProgressEntity(
        "e$n", "", posterUrl = null, positionMs = position, durationMs = 9_000, updatedAt = at, isFinished = finished,
    )

    /** The episode number, of six. */
    private fun entered(vararg rows: WatchProgressEntity) = upNextIndex((1..6).map(::ep), rows.toList())?.plus(1)

    @Test
    fun `it is the one after the last watched, not the first unwatched`() {
        assertEquals("nothing watched", null, entered())
        assertEquals("unwatched ones before it", 5, entered(row(4, 90), row(1, 50)))
        assertEquals("went back to an earlier one", 2, entered(row(4, 50), row(1, 90)))
    }

    @Test
    fun `an unfinished one is entered itself`() {
        assertEquals(4, entered(row(4, 90, finished = false, position = 1_000), row(3, 50)))
        assertEquals("the next one already queued", 5, entered(row(4, 90), row(5, 91, finished = false)))
    }

    @Test
    fun `the edges`() {
        assertEquals("marked together", 4, entered(row(1, 50), row(3, 50), row(2, 50)))
        assertEquals("nothing after it", 6, entered(row(6, 50)))
        assertEquals("another season's row", 3, entered(row(2, 10), row(99, 90)))
    }
}
