package com.aeriotv.android.core.data.db

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aeriotv.android.core.data.db.entity.EpgProgrammeEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A program found again under a new id moves its own cached row, and no other. How the row is found is held by QueryPlanTest. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class RemapProgramIdTest {
    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AerioDatabase::class.java)
        .allowMainThreadQueries().build()
    private val dao = db.epgProgrammeDao()
    private val start = 1_798_546_500_000L
    private val hour = 3_600_000L

    @After fun close() = db.close()

    private fun row(channel: String, startMillis: Long, programId: Int?, playlist: String = "p") = EpgProgrammeEntity(
        playlistId = playlist, channelId = channel, title = "t", description = "", startMillis = startMillis,
        endMillis = startMillis + hour, category = "", dispatcharrProgramId = programId, fetchedAt = start,
    )

    private suspend fun ids(playlist: String = "p") =
        dao.forPlaylist(playlist).associate { (it.channelId to (it.startMillis - start) / hour) to it.dispatcharrProgramId }

    @Test
    fun movesOnlyTheProgramsOwnRow() = runBlocking {
        dao.insertAll(
            listOf(
                row("disp:1", start, 10), row("disp:1", start + hour, 11), row("disp:2", start, 10),
                row("disp:1", start, 10, playlist = "other"),
            ),
        )
        // The feed's own tvg-id comes along as a second key and matches no row.
        assertEquals(1, dao.remapProgramId("p", listOf("disp:1", "cbc.ca"), start + 500, listOf(10), 90))
        assertEquals(mapOf(("disp:1" to 0L) to 90, ("disp:1" to 1L) to 11, ("disp:2" to 0L) to 10), ids())
        assertEquals(mapOf(("disp:1" to 0L) to 10), ids("other"))
        // The other channel with the same program, when it is reached.
        assertEquals(1, dao.remapProgramId("p", listOf("disp:2"), start, listOf(10), 90))
        assertEquals(90, ids()["disp:2" to 0L])
    }

    @Test
    fun aRowTheGuideAlreadyRenewedIsLeftAlone() = runBlocking {
        dao.insertAll(listOf(row("disp:1", start, 95), row("disp:2", start, null)))
        assertEquals(0, dao.remapProgramId("p", listOf("disp:1", "disp:2"), start, listOf(10, 90), 91))
        assertEquals(mapOf(("disp:1" to 0L) to 95, ("disp:2" to 0L) to null), ids())
    }

    @Test
    fun aSecondChangeOfIdIsFollowedFromEitherOldId() = runBlocking {
        dao.insertAll(listOf(row("disp:1", start, 90), row("disp:2", start, 10)))
        assertEquals(2, dao.remapProgramId("p", listOf("disp:1", "disp:2"), start, listOf(10, 90), 91))
    }
}
