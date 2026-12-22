package com.aeriotv.android.feature.reminders

import android.app.AlarmManager
import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.data.db.AerioDatabase
import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import com.aeriotv.android.core.data.db.entity.EpgProgrammeEntity
import com.aeriotv.android.core.data.db.entity.ReminderEntity
import com.aeriotv.android.core.data.db.entity.reminderKey
import com.aeriotv.android.core.guide.guideChannelId
import com.aeriotv.android.core.sync.SyncStamps
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The saved reminder, its alarm and its sync marks move together, against the real database. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class MovedRemindersFollowTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val db = Room.inMemoryDatabaseBuilder(context, AerioDatabase::class.java).allowMainThreadQueries().build()
    private val dao = db.reminderDao()
    private val minute = 60_000L
    private val start = System.currentTimeMillis() / 1000 * 1000 + 180 * minute
    private val now = start - 180 * minute
    private val until = start + 24 * 60 * minute

    @Before fun setUp() {
        SyncStamps.install(object : SyncStamps.Store {
            private val m = HashMap<String, String>()
            override fun get(name: String): String? = m[name]
            override fun put(name: String, value: String) { m[name] = value }
        })
    }

    @After fun tearDown() = db.close()

    private suspend fun channel(name: String, id: String, playlist: String = "p", url: String = "http://host/$id", tvg: String = "") =
        db.channelSnapshotDao().insertAll(
            listOf(
                ChannelSnapshotEntity(
                    playlistId = playlist, channelId = id, position = 0, name = name, url = url, groupTitle = "",
                    tvgID = tvg, tvgName = "", tvgLogo = "", channelNumber = null, dispatcharrChannelId = null, fetchedAt = now,
                ),
            ),
        )

    private suspend fun show(key: String, title: String, offset: Long, playlist: String = "p") =
        db.epgProgrammeDao().insertAll(
            listOf(
                EpgProgrammeEntity(
                    playlistId = playlist, channelId = key, title = title, description = "",
                    startMillis = start + offset * minute, endMillis = start + (offset + 30) * minute,
                    category = "", dispatcharrProgramId = null, fetchedAt = now,
                ),
            ),
        )

    private fun keyAt(offset: Long) = reminderKey("One", "Match", start + offset * minute)

    private suspend fun remind(offset: Long = 0, scope: String = "", playlist: String? = null) {
        val key = keyAt(offset)
        val r = ReminderEntity(
            key, "One", "Match", start + offset * minute, start + (offset + 30) * minute, key.hashCode(), playlist, scope,
        )
        dao.upsert(r)
        ReminderAlarms.schedule(context, r, now, "disp:a")
    }

    private fun alarms() = shadowOf(context.getSystemService(AlarmManager::class.java)).scheduledAlarms
        .map { it.triggerAtMs to shadowOf(it.operation).savedIntent.getStringExtra(ReminderBroadcastReceiver.EXTRA_CHANNEL_ID) }

    private suspend fun follow() = MovedReminders.follow(context, dao, "p", until, now)

    @Test
    fun theReminderItsAlarmAndItsSyncMarksMove() = runBlocking {
        channel("One", "disp:a")
        show("disp:a", "News", 0)
        show("disp:a", "Match", 20)
        remind()
        assertEquals(1, follow())
        val row = dao.allScopesOnce().single()
        assertEquals(keyAt(20), row.reminderKey)
        assertEquals(start + 20 * minute, row.startMillis)
        assertEquals(start + 50 * minute, row.endMillis)
        assertEquals(listOf(start + 15 * minute to "disp:a"), alarms())
        assertNotNull(SyncStamps.removedAt(SyncStamps.Cat.Reminders, keyAt(0)))
        assertNotNull(SyncStamps.touchedAt(SyncStamps.Cat.Reminders, keyAt(20)))
        assertEquals("a second load changes nothing", 0, follow())
    }

    @Test
    fun findsShowingsUnderEveryStoredKey() = runBlocking {
        val url = "http://host/live/1"
        for ((i, key) in listOf(M3UChannel(id = "x", name = "One", url = url).guideChannelId().value, "one.tv").withIndex()) {
            db.clearAllTables()
            channel("One", "x$i", url = url, tvg = "one.tv")
            show(key, "Match", 20)
            remind()
            assertEquals(key, 1, follow())
        }
        db.clearAllTables()
        channel("One", "disp:u")
        show("u", "Match", 20)
        remind()
        assertEquals("uuid", 1, follow())
    }

    @Test
    fun everyProfileMovesAndOnlyTheDefaultOneIsStamped() = runBlocking {
        channel("One", "disp:a")
        channel("One", "disp:a", playlist = "p@kid")
        show("disp:a", "Match", 20)
        remind(scope = "kid")
        assertEquals(1, follow())
        assertNull(SyncStamps.removedAt(SyncStamps.Cat.Reminders, keyAt(0)))
        remind()
        assertEquals(1, follow())
        assertEquals(setOf("", "kid"), dao.allScopesOnce().map { it.profileScope }.toSet())
        assertTrue(dao.allScopesOnce().all { it.reminderKey == keyAt(20) })
        assertEquals(1, alarms().size)
    }

    @Test
    fun aProfileThatStaysKeepsTheSharedAlarm() = runBlocking {
        channel("One", "disp:a")
        show("disp:a", "Match", 20)
        remind()
        remind(scope = "kid")
        remind(offset = 20, scope = "kid")
        assertEquals("the kid profile already has the new time", 1, follow())
        assertEquals(setOf(start - 5 * minute, start + 15 * minute), alarms().map { it.first }.toSet())
    }

    @Test
    fun anotherPlaylistsGuideDoesNotMoveIt() = runBlocking {
        channel("One", "disp:a")
        channel("One", "disp:b", playlist = "q")
        show("disp:a", "Match", 20)
        remind() // no playlist, and both have the channel
        assertEquals(0, follow())
        assertEquals(keyAt(0), dao.allScopesOnce().single().reminderKey)
    }

    @Test
    fun aReminderCancelledMeanwhileStaysGone() = runBlocking {
        remind()
        val old = dao.allScopesOnce().single()
        dao.deleteIn(old.reminderKey, "")
        assertEquals(false, dao.move(old, old.copy(reminderKey = "new")))
        assertTrue(dao.allScopesOnce().isEmpty())
    }
}
