package com.aeriotv.android.core.data.repository

import android.app.Application
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import com.aeriotv.android.perf.RefreshHarness
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A list that has not changed is not written again, and never at the price of keeping an old one. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class ChannelFingerprintTest {

    private fun ch(i: Int, name: String = "Channel $i") =
        M3UChannel(id = "disp:$i", name = name, url = "http://example.invalid/$i.ts", groupTitle = "g", channelNumber = "$i")

    private fun saved(block: suspend (RefreshHarness, List<M3UChannel>) -> Unit) = RefreshHarness().use { h ->
        runBlocking {
            h.db.playlistDao().upsert(PlaylistEntity(id = "s", name = "s", urlString = "http://h", sourceType = "DispatcharrApiKey", apiKey = "k"))
            val list = List(20) { ch(it) }
            h.repository.saveChannelsToCache("s", list)
            block(h, list)
        }
    }

    private suspend fun RefreshHarness.names() = db.channelSnapshotDao().forPlaylistKey("s").map { it.name }

    @Test
    fun theSameListLeavesTheRowsAlone() = saved { h, list ->
        val dao = h.db.channelSnapshotDao()
        // Behind the app's back, to see whether the rows are written: they are not.
        dao.setRadioKey("s", "disp:4", true)
        val before = dao.newestFetchedAtKey("s")!!
        Thread.sleep(5)
        h.repository.saveChannelsToCache("s", list)
        assertEquals(true, dao.forPlaylistKey("s")[4].isRadio)
        assertNotEquals(before, dao.newestFetchedAtKey("s"))
        assertEquals(20, h.db.playlistDao().byId("s")!!.channelCount)
    }

    @Test
    fun aChangeAndTheOldListAfterItAreBothStored() = saved { h, list ->
        val renamed = list.toMutableList().also { it[7] = ch(7, "Renamed") }
        h.repository.saveChannelsToCache("s", renamed)
        assertEquals(renamed.map { it.name }, h.names())
        h.repository.saveChannelsToCache("s", list)
        assertEquals(list.map { it.name }, h.names())
        h.repository.saveChannelsToCache("s", list.reversed())
        assertEquals(list.reversed().map { it.name }, h.names())
    }

    @Test
    fun deletedRowsComeBackWithTheSameList() = saved { h, list ->
        h.db.channelSnapshotDao().deleteForPlaylistKey("s")
        h.repository.saveChannelsToCache("s", list)
        assertEquals(list.map { it.name }, h.names())
        h.stamps.removeFingerprint("s")
        h.db.channelSnapshotDao().setRadioKey("s", "disp:4", true)
        h.repository.saveChannelsToCache("s", list)
        assertEquals(false, h.db.channelSnapshotDao().forPlaylistKey("s")[4].isRadio)
    }
}
