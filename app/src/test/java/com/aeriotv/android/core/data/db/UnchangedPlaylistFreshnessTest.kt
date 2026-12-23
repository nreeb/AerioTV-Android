package com.aeriotv.android.core.data.db

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A 304 makes the saved list as fresh as a new fetch, for that playlist only, and changes nothing else. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class UnchangedPlaylistFreshnessTest {

    private fun row(playlist: String, i: Int) = ChannelSnapshotEntity(
        playlistId = playlist, channelId = "$playlist-$i", position = i, name = "Channel $i",
        url = "http://example.invalid/$playlist/$i.ts", groupTitle = "g", tvgID = "", tvgName = "", tvgLogo = "",
        channelNumber = null, dispatcharrChannelId = null, fetchedAt = 1_000L,
    )

    @Test
    fun unchangedMovesTheAgeOfThatPlaylistOnly() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), AerioDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val dao = db.channelSnapshotDao()
            dao.insertAll((0 until 5).map { row("a", it) } + (0 until 5).map { row("b", it) })
            dao.markFetchedKey("a", 9_000L)
            assertEquals(9_000L, dao.newestFetchedAtKey("a"))
            assertEquals(1_000L, dao.newestFetchedAtKey("b"))
        } finally {
            db.close()
        }
    }
}
