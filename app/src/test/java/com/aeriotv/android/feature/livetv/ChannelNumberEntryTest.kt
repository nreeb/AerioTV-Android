package com.aeriotv.android.feature.livetv

import com.aeriotv.android.core.data.M3UChannel
import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelNumberEntryTest {

    private val channels = listOf("7", "1241", "12417").map {
        M3UChannel(id = it, name = "Channel $it", url = "", channelNumber = it)
    }

    private fun type(number: String) = number.fold("", ::withDigit)

    @Test
    fun `a five digit number finds its own channel`() {
        assertEquals("12417", resolveChannelNumber(type("12417"), channels)?.id)
    }

    @Test
    fun `shorter numbers and leading zeros still work`() {
        assertEquals("1241", resolveChannelNumber(type("1241"), channels)?.id)
        assertEquals("7", resolveChannelNumber(type("007"), channels)?.id)
    }

    @Test
    fun `digits past the limit are dropped`() {
        assertEquals("123456", type("12345678"))
    }
}
