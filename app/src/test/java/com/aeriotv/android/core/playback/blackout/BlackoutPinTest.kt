package com.aeriotv.android.core.playback.blackout

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlackoutPinTest {
    private val feed = BlackoutFeed(7, "Sports Alternate", "hash7")
    private val channel = "http://10.0.0.5:9191/proxy/ts/stream/uuid-1"
    private val direct = "http://10.0.0.5:9191/proxy/ts/stream/hash7"

    @After fun tearDown() = BlackoutPin.clear()

    @Test fun aRecoveryStaysOnTheFeed() {
        BlackoutPin.pin("disp:uuid-1", feed)
        assertEquals(direct, BlackoutPin.recoveryUrl("disp:uuid-1", channel))
    }

    @Test fun aRecoveryFollowsANewServerAddress() {
        BlackoutPin.pin("disp:uuid-1", feed)
        assertEquals(
            "https://tv.example.com/proxy/ts/stream/hash7",
            BlackoutPin.recoveryUrl("disp:uuid-1", "https://tv.example.com/proxy/ts/stream/uuid-1"),
        )
    }

    @Test fun anotherChannelKeepsItsOwnAddress() {
        assertEquals(channel, BlackoutPin.recoveryUrl("disp:uuid-1", channel))
        BlackoutPin.pin("disp:uuid-2", feed)
        assertEquals(channel, BlackoutPin.recoveryUrl("disp:uuid-1", channel))
    }

    @Test fun openingTheFeedKeepsThePin() {
        BlackoutPin.pin("disp:uuid-1", feed)
        BlackoutPin.onPrimed("$direct?output_profile=3")
        assertEquals(7, BlackoutPin.feedFor("disp:uuid-1"))
    }

    @Test fun openingTheChannelEndsThePin() {
        BlackoutPin.pin("disp:uuid-1", feed)
        BlackoutPin.onPrimed(channel)
        assertFalse(BlackoutPin.isPinned("disp:uuid-1"))
        assertNull(BlackoutPin.feedFor("disp:uuid-1"))
    }

    @Test fun anAddressWithoutAStreamIdSaysNothing() {
        // Forced HLS opens a playlist address of its own for the same feed.
        BlackoutPin.pin("disp:uuid-1", feed)
        BlackoutPin.onPrimed("http://10.0.0.5:9191/proxy/hls/token/index.m3u8")
        assertTrue(BlackoutPin.isPinned("disp:uuid-1"))
    }
}
