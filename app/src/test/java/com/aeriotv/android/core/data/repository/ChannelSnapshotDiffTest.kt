package com.aeriotv.android.core.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.data.db.AerioDatabase
import com.aeriotv.android.core.data.db.dao.ChannelSnapshotDao
import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Saving a channel list stores exactly that list, and touches only the rows that differ. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class ChannelSnapshotDiffTest {

    private fun ch(i: Int, name: String = "Channel $i") = M3UChannel(
        id = "disp:$i", name = name, url = "http://example.invalid/$i.ts", groupTitle = "g${i % 7}",
        tvgID = "t$i", tvgName = "", tvgLogo = "http://example.invalid/$i.png", channelNumber = "$i",
        rawAttributes = emptyMap(),
    )

    private fun withDao(block: suspend (ChannelSnapshotDao) -> Unit) {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), AerioDatabase::class.java,
        ).allowMainThreadQueries().build()
        try { runBlocking { block(db.channelSnapshotDao()) } } finally { db.close() }
    }

    private fun ChannelSnapshotEntity.plain() = copy(id = 0, position = 0, fetchedAt = 0)
    private fun M3UChannel.plain() = toCacheEntity("p", 0, 0L)

    private suspend fun ChannelSnapshotDao.check(channels: List<M3UChannel>, now: Long) {
        assertEquals(channels.map { it.plain() }, forPlaylistKey("p").map { it.plain() })
        assertEquals(if (channels.isEmpty()) null else now, newestFetchedAtKey("p"))
    }

    @Test
    fun theSameListWritesNoRow() = withDao { dao ->
        val list = List(2_500) { ch(it) }
        assertEquals(2_500, ChannelSnapshotDiff.save(dao, "p", list, 1L).added)
        val before = dao.forPlaylistKey("p").map { it.id }
        assertEquals(ChannelSnapshotDiff.Result(0, 0, 0, 0, 2_500), ChannelSnapshotDiff.save(dao, "p", list, 2L))
        dao.check(list, 2L)
        assertEquals(before, dao.forPlaylistKey("p").map { it.id })
    }

    @Test
    fun aGameAddedInTheMiddleMovesNobody() = withDao { dao ->
        val list = List(2_000) { ch(it) }
        ChannelSnapshotDiff.save(dao, "p", list, 1L)
        val more = list.take(900) + ch(5_000) + ch(5_001) + list.drop(900)
        assertEquals(ChannelSnapshotDiff.Result(2, 0, 0, 0, 2_000), ChannelSnapshotDiff.save(dao, "p", more, 2L))
        dao.check(more, 2L)
        assertEquals(ChannelSnapshotDiff.Result(0, 2, 0, 0, 2_000), ChannelSnapshotDiff.save(dao, "p", list, 3L))
        dao.check(list, 3L)
    }

    @Test
    fun aChangedChannelIsTheOnlyOneWritten() = withDao { dao ->
        val list = List(50) { ch(it) }
        ChannelSnapshotDiff.save(dao, "p", list, 1L)
        val renamed = list.toMutableList().also { it[20] = ch(20, "Renamed") }
        assertEquals(ChannelSnapshotDiff.Result(0, 0, 1, 0, 49), ChannelSnapshotDiff.save(dao, "p", renamed, 2L))
        dao.check(renamed, 2L)
        // What the app changed in place is put back by the next list, as before.
        dao.setRadioKey("p", "disp:3", true)
        assertEquals(1, ChannelSnapshotDiff.save(dao, "p", renamed, 3L).updated)
        dao.check(renamed, 3L)
    }

    @Test
    fun oneChannelMovedToTheFrontMovesOnlyItself() = withDao { dao ->
        val list = List(100) { ch(it) }
        ChannelSnapshotDiff.save(dao, "p", list, 1L)
        val moved = listOf(list.last()) + list.dropLast(1)
        assertEquals(ChannelSnapshotDiff.Result(0, 0, 0, 1, 99), ChannelSnapshotDiff.save(dao, "p", moved, 2L))
        dao.check(moved, 2L)
    }

    @Test
    fun rowsStoredWithoutGapsGetThemOnce() = withDao { dao ->
        val list = List(30) { ch(it) }
        dao.insertAll(list.mapIndexed { i, c -> c.toCacheEntity("p", i, 1L) })
        assertEquals(30, ChannelSnapshotDiff.save(dao, "p", list, 2L).unchanged)
        val more = list.take(10) + ch(99) + list.drop(10)
        assertEquals(ChannelSnapshotDiff.Result(1, 0, 0, 30, 0), ChannelSnapshotDiff.save(dao, "p", more, 3L))
        dao.check(more, 3L)
        val again = more.take(5) + ch(98) + more.drop(5)
        assertEquals(ChannelSnapshotDiff.Result(1, 0, 0, 0, 31), ChannelSnapshotDiff.save(dao, "p", again, 4L))
        dao.check(again, 4L)
    }

    @Test
    fun anotherPlaylistAndRepeatedStoredUrls() = withDao { dao ->
        dao.insertAll(listOf(ch(1).toCacheEntity("other", 0, 1L), ch(1).toCacheEntity("p", 0, 1L), ch(1).toCacheEntity("p", 1, 1L)))
        assertEquals(1, ChannelSnapshotDiff.save(dao, "p", listOf(ch(1)), 2L).removed)
        dao.check(listOf(ch(1)), 2L)
        ChannelSnapshotDiff.save(dao, "p", emptyList(), 3L)
        dao.check(emptyList(), 3L)
        assertEquals(listOf(1L), dao.forPlaylistKey("other").map { it.fetchedAt })
    }

    @Test
    fun anyChangeStoresExactlyTheNewList() = withDao { dao ->
        val random = Random(39)
        var list = List(60) { ch(it) }
        for (now in 1L..150L) {
            val next = list.filter { random.nextInt(12) != 0 }.toMutableList()
            repeat(random.nextInt(6)) { next.add(random.nextInt(next.size + 1), ch(1_000 * now.toInt() + it)) }
            if (next.isNotEmpty() && random.nextInt(3) == 0) next.add(random.nextInt(next.size), next.removeAt(random.nextInt(next.size)))
            if (random.nextInt(20) == 0) next.shuffle(random)
            for (i in next.indices) if (random.nextInt(25) == 0) next[i] = next[i].copy(name = "n$now")
            list = next.distinctBy { it.url }
            ChannelSnapshotDiff.save(dao, "p", list, now)
            dao.check(list, now)
        }
    }

    @Test
    fun positionsAlwaysRise() {
        val random = Random(7)
        repeat(500) {
            val stored = IntArray(random.nextInt(1, 40)) { if (random.nextInt(3) == 0) Int.MIN_VALUE else random.nextInt(0, 60) }
            val out = ChannelSnapshotDiff.positions(stored)
            assertTrue(stored.toList().toString(), out.toList().zipWithNext().all { (a, b) -> a < b } && out[0] >= 0)
        }
        val end = ChannelSnapshotDiff.positions(intArrayOf(5, Int.MAX_VALUE - 1, Int.MIN_VALUE))
        assertTrue(end.toList().toString(), end[0] < end[1] && end[1] < end[2])
    }
}
