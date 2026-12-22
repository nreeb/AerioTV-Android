package com.aeriotv.android.feature.playlist

import com.aeriotv.android.core.data.M3UChannel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideChannelsSameTest {
    private fun ch(i: Int, raw: Map<String, String> = emptyMap()) = M3UChannel(
        id = "id-$i", name = "Ch $i", url = "http://x/$i", channelNumber = "$i", groupTitle = "G${i % 3}",
        tvgID = "t$i", rawAttributes = raw,
    )

    private val parsed = List(50) { ch(it, mapOf("tvg-id" to "t$it", "group-title" to "G${it % 3}")) }
    private val cached = List(50) { ch(it) }

    @Test fun `the same instance is the same, even empty`() {
        assertTrue(GuideChannelsSame.same(parsed, parsed))
        val none = emptyList<M3UChannel>()
        assertTrue(GuideChannelsSame.same(none, none))
    }

    @Test fun `equal lists are the same`() {
        assertTrue(GuideChannelsSame.same(cached, List(50) { ch(it) }))
    }

    @Test fun `a cached list without raw attributes matches the parsed one, both ways`() {
        assertTrue(GuideChannelsSame.same(cached, parsed))
        assertTrue(GuideChannelsSame.same(parsed, cached))
    }

    @Test fun `a changed field the guide reads is a change`() {
        assertFalse(GuideChannelsSame.same(cached, parsed.toMutableList().also { it[20] = it[20].copy(name = "Renamed") }))
        assertFalse(GuideChannelsSame.same(cached, parsed.toMutableList().also { it[49] = it[49].copy(tvgLogo = "http://x/logo") }))
        assertFalse(GuideChannelsSame.same(cached, parsed.toMutableList().also { it[0] = it[0].copy(channelNumber = "900") }))
    }

    @Test fun `a different order or size is a change`() {
        assertFalse(GuideChannelsSame.same(cached, parsed.reversed()))
        assertFalse(GuideChannelsSame.same(cached, parsed.dropLast(1)))
        assertFalse(GuideChannelsSame.same(cached, parsed + ch(50)))
    }

    @Test fun `two different empty lists are not the same`() {
        assertFalse(GuideChannelsSame.same(ArrayList(), ArrayList()))
    }
}
