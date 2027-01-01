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
 * stream either. Now a recovery keeps the feed ([recoveryUrl]), and a close or a tune to
 * anything else ends the pin, whoever started it.
 */
object BlackoutPin {
    private class Pin(val channelId: String, val feed: BlackoutFeed)

    @Volatile private var pin: Pin? = null

    /** Feeds that were playing when the viewer left their channel, for [resume]. */
    private val left = mutableMapOf<String, BlackoutFeed>()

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

    /** The player is about to open [url]: anything else than the feed ends the pin. */
    fun onPrimed(url: String) {
        // Forced HLS plays the same feed from a session address of its own.
        if (url.contains("/proxy/hls/")) return
        val id = BlackoutFeedUrl.streamId(url)
        left.remove("disp:$id")
        val p = pin ?: return
        if (id == p.feed.hash) return
        left[p.channelId] = p.feed
        clear()
    }

    /**
     * The player takes over the connection that was kept for [channelId] after the viewer
     * left it. If that was a picked feed it still is one. Returns the address to open when
     * the kept connection ends.
     */
    fun resume(channelId: String, channelUrl: String): String {
        val feed = left[channelId]
        onPrimed(channelUrl)
        val url = feed?.let { BlackoutFeedUrl.forHash(channelUrl, it.hash) } ?: return channelUrl
        pin(channelId, feed)
        return url
    }

    /** The address a recovery of [channelId] should open, given the channel's own [channelUrl]. */
    fun recoveryUrl(channelId: String, channelUrl: String): String {
        val p = pin?.takeIf { it.channelId == channelId } ?: return channelUrl
        return BlackoutFeedUrl.forHash(channelUrl, p.feed.hash) ?: channelUrl
    }
}
