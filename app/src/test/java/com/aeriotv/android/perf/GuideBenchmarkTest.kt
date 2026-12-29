package com.aeriotv.android.perf

import com.aeriotv.android.core.data.EPGProgramme
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.data.db.entity.PlaylistEntity
import com.aeriotv.android.core.guide.GuideIdentityHash
import com.aeriotv.android.core.parser.XMLTVParser
import java.io.File
import java.util.Random
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Reading a guide and writing it and the channel list to the database, held to
 * `perf/baselines/jvm/guide.json`. Runs with -Pbench; see docs/Performance.md. SQLite is native
 * code that the calibration workload does not track well from machine to machine, so the database cases have
 * a wider time tolerance; the ratio test in [EpgMergeGuardTest] and the query plans hold their shape.
 */
@RunWith(RobolectricTestRunner::class)
class GuideBenchmarkTest {
    @Before fun gate() = Bench.requireRun()

    private val dir = File(System.getProperty("java.io.tmpdir"), "aerio-perf-fixtures").apply { mkdirs() }

    private fun channels(n: Int): List<M3UChannel> {
        val rnd = Random(5)
        return List(n) { i ->
            M3UChannel(
                id = "disp:uuid-${i.toString().padStart(8, '0')}-aaaa-bbbb-cccc-dddddddddddd",
                name = DispatcharrFixtures.name(rnd, i), url = "http://dispatcharr.test/proxy/ts/stream/uuid-$i",
                groupTitle = "Group ${i % 40}", tvgID = "ch$i.us", tvgName = "Channel $i",
                tvgLogo = "http://dispatcharr.test/api/channels/logos/$i/cache/", channelNumber = (1 + i).toString(),
                dispatcharrChannelId = i, catchupDays = if (i % 9 == 0) 3 else 0, catchupStreamId = if (i % 9 == 0) "$i" else null,
            )
        }
    }

    @Test
    fun guide() {
        val suite = Bench.Suite("guide")
        val shape = XmltvFixtures.Shape(channels = 750, perChannel = 100)
        val file = XmltvFixtures.write(File(dir, "guide-bench.xml"), shape)
        suite.case("xmltv.all.75k") { check(XMLTVParser.parseFile(file).size == 75_000) }
        // The common case: a playlist that has one in ten of the feed's channels.
        val known = (0 until shape.channels step 10).map { XmltvFixtures.channelKey(it) }.toHashSet()
        suite.case("xmltv.tenth.75k") { check(XMLTVParser.parseFile(file, known).size == known.size * shape.perChannel) }

        // The guide's identity check runs over every channel on each launch, ahead of the first
        // programmes; two sizes so growth faster than the list shows.
        val ids8k = channels(7_894)
        val ids50k = channels(50_000)
        suite.case("identity.entries.8k") { check(GuideIdentityHash.entries(ids8k).size == ids8k.size) }
        suite.case("identity.entries.50k") { check(GuideIdentityHash.entries(ids50k).size == ids50k.size) }

        RefreshHarness().use { h ->
            val now = System.currentTimeMillis()
            val list = channels(7_894)
            runBlocking {
                h.db.playlistDao().upsert(PlaylistEntity(id = "s", name = "s", urlString = "http://h", sourceType = "DispatcharrApiKey", apiKey = "k"))
                h.repository.saveChannelsToCache("s", list)
            }
            // One more game than the last time, then one fewer: rows are compared and one is written.
            val more = list.take(4_000) + channels(7_895).last() + list.drop(4_000)
            var longer = false
            suite.case("db.channels.save.8k", tolerance = DB) {
                longer = !longer
                runBlocking { h.repository.saveChannelsToCache("s", if (longer) more else list) }
            }
            runBlocking { h.repository.saveChannelsToCache("s", list) }
            suite.case("db.channels.same.8k", tolerance = DB) { runBlocking { h.repository.saveChannelsToCache("s", list) } }
            // Every guide save reads the catch-up window from the whole channel list; with ten
            // programmes to write, that is all there is to see.
            val ten = List(10) { i ->
                EPGProgramme(channelId = "disp:ch$i", title = "t$i", description = "", startMillis = now + i * 3_600_000L, endMillis = now + (i + 1) * 3_600_000L, category = "")
            }
            suite.case("db.guide.save.small", tolerance = DB) { runBlocking { h.repository.saveEpgToCache("s", ten) } }
            // Whole-second times, as real guides have, so many channels share a span.
            val rows = guideRows(2_000, 8, now, wholeSeconds = true)
            suite.case("db.guide.merge.16k", tolerance = DB) { runBlocking { h.db.epgProgrammeDao().mergeForPlaylist("p", rows, now) } }
            suite.verify()
        }
    }

    private companion object { const val DB = 0.5 }
}
