package com.aeriotv.android.core.playback.blackout

/**
 * Which feed of a channel the blackout check has pinned the player to.
 *
 * While pinned, the player is playing /proxy/ts/stream/<stream_hash> directly, a
 * session of its own that is NOT the channel's shared session. Two things that
 * watch the channel's session must stand down so they do not undo the pin:
 * the failover walk (it would change_stream the channel under everyone else) and
 * the status follower (it would read the channel session's different upstream as
 * an external switch, or its absence as a dead session, and pull playback back).
 *
 * So the pin has to be true exactly as long as the feed plays. A real server's log of
 * 2026-12-31 showed it was not: a feed that ended with an error was replaced by the
 * channel's own stream (the notice), with the pin left on, so nothing recovered that
 * stream either. Now a recovery keeps the feed ([recoveryUrl]), and a tune to any other
 * live stream ends the pin ([onPrimed]), whoever started it.
 */
object BlackoutPin {
    private class Pin(val channelId: String, val feed: BlackoutFeed)

    @Volatile private var pin: Pin? = null

    /** Call before the feed is played. */
    fun pin(channelId: String, feed: BlackoutFeed) {
        pin = Pin(channelId, feed)
    }

    fun clear() {
        pin = null
    }

    /** True while [channelId] is the pinned channel. */
    fun isPinned(channelId: String?): Boolean = feedFor(channelId) != null

    /** The pinned feed's id for [channelId], or null when it is not pinned. */
    fun feedFor(channelId: String?): Int? =
        pin?.takeIf { channelId != null && it.channelId == channelId }?.feed?.id

    /** The player is about to open [url]: another live stream than the feed ends the pin. */
    fun onPrimed(url: String) {
        val id = BlackoutFeedUrl.streamId(url) ?: return
        if (id != pin?.feed?.hash) clear()
    }

    /** The address a recovery of [channelId] should open, given the channel's own [channelUrl]. */
    fun recoveryUrl(channelId: String, channelUrl: String): String {
        val p = pin?.takeIf { it.channelId == channelId } ?: return channelUrl
        return BlackoutFeedUrl.forHash(channelUrl, p.feed.hash) ?: channelUrl
    }
}
