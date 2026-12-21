package com.aeriotv.android.perf

import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.guide.sha1Hex
import com.aeriotv.android.core.network.DispatcharrChannel
import com.aeriotv.android.core.network.DispatcharrEpgData
import com.aeriotv.android.core.network.DispatcharrListDecodeTest
import com.aeriotv.android.core.network.DispatcharrVODMovie
import com.aeriotv.android.core.network.GridInstant
import com.aeriotv.android.core.network.decodeListPage
import com.aeriotv.android.core.network.decodeVodPage
import com.aeriotv.android.core.network.sortedForGuide
import com.aeriotv.android.core.parser.M3UParser
import com.aeriotv.android.core.parser.XmltvDate
import java.io.File
import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * The computing half of a playlist refresh, held to `perf/baselines/jvm/refresh.json`: reading an
 * M3U, decoding Dispatcharr's lists, ordering channels and reading guide times. No network and no
 * database. Runs with -Pbench; see docs/Performance.md. The sizes are a real server's (7,894
 * channels, 16,746 guide entries) and a large provider's.
 */
class RefreshBenchmarkTest {
    @Before fun gate() = Bench.requireRun()

    private val json = DispatcharrListDecodeTest.json
    private val dir = File(System.getProperty("java.io.tmpdir"), "aerio-perf-fixtures").apply { mkdirs() }

    private fun stamps(n: Int, stamp: (Random) -> String): List<String> {
        val rnd = Random(9)
        return List(n) { stamp(rnd) }
    }

    @Test
    fun refresh() {
        val suite = Bench.Suite("refresh")
        val vod = Regex("/(?:movie|series)/", RegexOption.IGNORE_CASE)

        for ((label, scale) in listOf("18k" to 0.0625, "73k" to 0.25)) {
            val shape = M3uFixtures.xcPanel(scale)
            val file = M3uFixtures.write(File(dir, "panel-$scale.m3u"), shape)
            suite.case("m3u.panel.$label") {
                val kept = ArrayList<M3UChannel>()
                M3UParser.parseFile(file) { ch ->
                    if (ch.url.contains("/live/", ignoreCase = true) || !vod.containsMatchIn(ch.url)) kept.add(ch)
                }
                check(kept.size == shape.live)
            }
        }
        suite.growth("m3u.panel.18k", "m3u.panel.73k", ratio = 4.0)

        for ((label, n) in listOf("8k" to 7_894, "30k" to 30_000)) {
            val body = DispatcharrFixtures.channelsJson(n)
            // 170 MB a pass for the large one, so its time follows the garbage collector; the small
            // one holds the same code to the usual limit, and the growth check ties the two.
            suite.case("dispatcharr.channels.$label", tolerance = if (n < 10_000) Bench.TOLERANCE else 0.5) {
                check(decodeListPage(json, body, DispatcharrChannel.serializer())!!.items.size == n)
            }
        }
        suite.growth("dispatcharr.channels.8k", "dispatcharr.channels.30k", ratio = 3.8)

        val epgData = DispatcharrFixtures.epgDataJson(60_000)
        suite.case("dispatcharr.epgdata.60k") {
            check(decodeListPage(json, epgData, DispatcharrEpgData.serializer())!!.items.size == 60_000)
        }

        val page = DispatcharrFixtures.vodMoviesPage(100)
        val url = "http://dispatcharr.test/api/vod/movies/?page_size=100"
        suite.case("dispatcharr.vod.200pages") {
            var rows = 0
            repeat(200) { rows += decodeVodPage(json, page, DispatcharrVODMovie.serializer(), url, "/api/vod/movies/").third.size }
            check(rows == 20_000)
        }

        val rnd = Random(4)
        val channels = List(50_000) { i ->
            DispatcharrChannel(
                id = i, name = DispatcharrFixtures.name(rnd, i), uuid = "u$i",
                channelNumber = if (rnd.nextInt(20) == 0) null else rnd.nextInt(5000).toDouble(),
            )
        }
        suite.case("channels.sort.50k") { check(channels.sortedForGuide().size == channels.size) }

        fun day(r: Random, format: String) = format.format(1 + r.nextInt(12), 1 + r.nextInt(28), r.nextInt(24), r.nextInt(60))
        val grid = stamps(200_000) { day(it, "2026-%02d-%02dT%02d:%02d:00") + if (it.nextBoolean()) "Z" else "+00:00" }
        suite.case("time.grid.200k") { var sum = 0L; for (s in grid) sum += GridInstant.parse(s)!!; check(sum > 0) }

        // Without a zone was the shape that once threw an exception for every programme.
        for ((label, zone) in listOf("zone" to " +0000", "nozone" to "")) {
            val xmltv = stamps(200_000) { day(it, "2026%02d%02d%02d%02d") + "00" + zone }
            suite.case("time.xmltv.$label.200k") { var sum = 0L; for (s in xmltv) sum += XmltvDate.parse(s)!!; check(sum > 0) }
        }

        val urls = List(53_000) { "http://panel.example:8080/live/user/pass/${rnd.nextInt(1_000_000)}.ts" }
        suite.case("guide.keys.53k") { var n = 0; for (u in urls) n += sha1Hex(u).length; check(n == urls.size * 40) }

        suite.verify()
    }
}

/** What the parsers must answer, whatever their speed. Runs in every build. */
class RefreshParsingTest {
    private val dir = File(System.getProperty("java.io.tmpdir"), "aerio-perf-fixtures").apply { mkdirs() }

    @Test
    fun `an M3U that is not UTF-8 is read as Latin-1`() {
        val f = M3uFixtures.write(File(dir, "latin1.m3u"), M3uFixtures.plain(50), nonUtf8Tail = true)
        val groups = ArrayList<String>()
        M3UParser.parseFile(f) { groups.add(it.groupTitle) }
        assertEquals(51, groups.size)
        assertEquals("é decoded as Latin-1", 'é', groups.last().last())
    }

    @Test
    fun `a guide key is the plain SHA-1 in lower case hex`() {
        val rnd = Random(8)
        for (s in List(2_000) { "http://panel.example/live/${rnd.nextInt(1_000_000)}.ts" } + listOf("", " x ", "é€😀")) {
            val expected = java.security.MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
            assertEquals(expected, sha1Hex(s))
        }
    }
}
