package com.aeriotv.android.core.data

import com.aeriotv.android.core.data.db.entity.ChannelSnapshotEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The launch reads the snapshot once for both the channel list and its newest fetch time. These
 * pin that one pass to what the two separate steps gave: `map { toChannel() }.distinctBy { url }`
 * and SQL `MAX(fetchedAt)` over every row.
 */
class SnapshotChannelsTest {
    private fun row(i: Int, url: String = "http://h/$i", fetchedAt: Long = 1_000L) = ChannelSnapshotEntity(
        playlistId = "p", channelId = "disp:$i", position = i, name = "Channel $i", url = url,
        groupTitle = "Group ${i % 3}", tvgID = "ch$i", tvgName = "Ch $i", tvgLogo = "http://h/logo/$i",
        channelNumber = "$i", dispatcharrChannelId = i, catchupDays = if (i % 2 == 0) 3 else 0,
        catchupStreamId = if (i % 2 == 0) "$i" else null, isRadio = i == 4,
        drmLicenseType = if (i == 5) "clearkey" else null, drmLicenseKey = if (i == 5) "k" else null,
        fetchedAt = fetchedAt,
    )

    @Test
    fun `no rows is an empty list and no fetch time`() {
        val read = SnapshotChannels.read(emptyList())
        assertTrue(read.channels.isEmpty())
        assertNull(read.newestFetchedAt)
    }

    @Test
    fun `channels keep saved order and every field`() {
        val rows = List(8) { row(it) }
        val read = SnapshotChannels.read(rows)
        assertEquals(rows.map { it.channelId }, read.channels.map { it.id })
        val five = read.channels[5]
        assertEquals("Channel 5", five.name)
        assertEquals("http://h/5", five.url)
        assertEquals("Group 2", five.groupTitle)
        assertEquals("ch5", five.tvgID)
        assertEquals("Ch 5", five.tvgName)
        assertEquals("http://h/logo/5", five.tvgLogo)
        assertEquals("5", five.channelNumber)
        assertEquals(5, five.dispatcharrChannelId)
        assertEquals("clearkey", five.drmLicenseType)
        assertEquals("k", five.drmLicenseKey)
        assertEquals(3, read.channels[4].catchupDays)
        assertEquals("4", read.channels[4].catchupStreamId)
        assertTrue(read.channels[4].isRadio)
    }

    @Test
    fun `a repeated url keeps the first row only`() {
        val rows = listOf(row(0), row(1, url = "http://h/same"), row(2), row(3, url = "http://h/same"))
        assertEquals(listOf("disp:0", "disp:1", "disp:2"), SnapshotChannels.read(rows).channels.map { it.id })
    }

    @Test
    fun `newest fetch time is the largest over every row, dropped duplicates included`() {
        val rows = listOf(
            row(0, fetchedAt = 50L),
            row(1, url = "http://h/same", fetchedAt = 70L),
            row(2, url = "http://h/same", fetchedAt = 900L),
            row(3, fetchedAt = 60L),
        )
        assertEquals(900L, SnapshotChannels.read(rows).newestFetchedAt)
        assertEquals(rows.maxOf { it.fetchedAt }, SnapshotChannels.read(rows).newestFetchedAt)
    }
}
