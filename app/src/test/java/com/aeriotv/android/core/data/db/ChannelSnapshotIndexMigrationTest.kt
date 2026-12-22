package com.aeriotv.android.core.data.db

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import com.aeriotv.android.core.di.DatabaseModule
import java.util.Random
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The cold-launch channel read (`ChannelSnapshotDao.forPlaylistKey`) on the playlist + position
 * index returns exactly the rows plain SQL does, in saved order, for each snapshot key. And a
 * version 45 database swaps the playlist-only index for it without losing a row.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class ChannelSnapshotIndexMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "channel-snapshot-index.db"
    private val index = "index_channel_snapshot_playlistId_position"
    private val oldIndex = "index_channel_snapshot_playlistId"

    @After fun clean() { context.deleteDatabase(name) }

    /** Rows for three snapshot keys, inserted out of position order and interleaved. */
    private fun rows(seed: Long): List<ChannelSnapshotEntity> {
        val out = ArrayList<ChannelSnapshotEntity>()
        for (key in listOf("p", "p@kid", "other")) {
            for (i in 0 until 400) {
                out += ChannelSnapshotEntity(
                    playlistId = key, channelId = "disp:$key-$i", position = i, name = "Channel $i",
                    url = "http://h/$key/$i", groupTitle = "Group ${i % 7}", tvgID = "ch$i", tvgName = "Ch $i",
                    tvgLogo = "", channelNumber = "${1000 - i}", dispatcharrChannelId = i, fetchedAt = 1_000L + i,
                )
            }
        }
        return out.shuffled(Random(seed))
    }

    @Test
    fun returnsEachSnapshotInSavedOrder() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AerioDatabase::class.java).allowMainThreadQueries().build()
        db.channelSnapshotDao().insertAll(rows(1))
        val raw = db.openHelper.readableDatabase
        for (key in listOf("p", "p@kid", "other", "missing")) {
            val got = db.channelSnapshotDao().forPlaylistKey(key).map { it.id }
            val want = raw.query(
                "SELECT id FROM channel_snapshot NOT INDEXED WHERE playlistId = '$key' ORDER BY position ASC",
            ).use { c -> buildList { while (c.moveToNext()) add(c.getLong(0)) } }
            assertEquals("snapshot $key", want, got)
        }
        assertEquals((0 until 400).toList(), db.channelSnapshotDao().forPlaylistKey("p@kid").map { it.position })
        db.close()
    }

    @Test
    fun version45GainsTheIndexAndKeepsItsRows() = runBlocking {
        fun build(vararg m: androidx.room.migration.Migration) =
            Room.databaseBuilder(context, AerioDatabase::class.java, name).addMigrations(*m).allowMainThreadQueries().build()
        context.deleteDatabase(name)
        val old = build()
        old.channelSnapshotDao().insertAll(rows(2))
        val before = old.openHelper.readableDatabase.query("SELECT count(*) FROM channel_snapshot").use { it.moveToFirst(); it.getLong(0) }
        old.openHelper.writableDatabase.apply {
            // As version 45 had it: the playlist-only index and no other.
            execSQL("DROP INDEX `$index`")
            execSQL("CREATE INDEX `$oldIndex` ON `channel_snapshot` (`playlistId`)")
            version = 45
        }
        old.close()

        // Room checks the upgraded table and its indexes against the entity on open.
        val now = build(DatabaseModule.MIGRATION_45_46)
        val r = now.openHelper.readableDatabase
        assertEquals(46, r.version)
        assertEquals(before, r.query("SELECT count(*) FROM channel_snapshot").use { it.moveToFirst(); it.getLong(0) })
        assertEquals(1L, r.query("SELECT count(*) FROM sqlite_master WHERE name = '$index'").use { it.moveToFirst(); it.getLong(0) })
        // The playlist-only index is gone: the new one serves its lookups.
        assertEquals(0L, r.query("SELECT count(*) FROM sqlite_master WHERE name = '$oldIndex'").use { it.moveToFirst(); it.getLong(0) })
        assertEquals(400, now.channelSnapshotDao().forPlaylistKey("p").size)
        assertTrue(now.channelSnapshotDao().newestFetchedAtKey("p") == 1_399L)
        now.close()
    }

    @Test
    fun theStepCanRunTwice() {
        val db = Room.inMemoryDatabaseBuilder(context, AerioDatabase::class.java).allowMainThreadQueries().build()
        val sql = db.openHelper.writableDatabase
        DatabaseModule.MIGRATION_45_46_SQL.forEach(sql::execSQL)
        DatabaseModule.MIGRATION_45_46_SQL.forEach(sql::execSQL)
        db.close()
    }
}
