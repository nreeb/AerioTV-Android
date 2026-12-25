package com.aeriotv.android.core.playback.blackout

/** One playable feed of a channel (a Dispatcharr stream). */
data class BlackoutFeed(
    val id: Int,
    val name: String,
    /** stream_hash: /proxy/ts/stream/<hash> plays this feed alone. */
    val hash: String,
)

/** What the walk found. */
sealed interface BlackoutWalkResult {
    /** [feed] is playing real picture; the walk stopped on it. */
    data class Found(val feed: BlackoutFeed, val skipped: List<BlackoutFeed>) : BlackoutWalkResult

    /** Every feed was blacked out (or would not play). */
    data class AllBlackedOut(val skipped: List<BlackoutFeed>) : BlackoutWalkResult

    /** The picture could not be read (no surface, capture refused). */
    data class NotCheckable(val reason: String) : BlackoutWalkResult

    /** With requireMotion: no other feed has a moving picture. */
    data object NoneMoving : BlackoutWalkResult
}

/** What the walk needs from the player; the app implements it, tests fake it. */
interface BlackoutWalkPorts {
    /** Frames of whatever is playing now, or null when the picture can't be read. */
    suspend fun sample(): List<LumaFrame>?

    /** Switch playback to [feed] and wait for its picture; false when it will not start. */
    suspend fun play(feed: BlackoutFeed): Boolean

    /** Progress for the viewer: checking [position] of [total]. */
    fun progress(position: Int, total: Int, feed: BlackoutFeed)
}

/**
 * Walks a channel's other feeds until one shows real picture.
 *
 * The viewer pressed the button, so the playing feed is a blackout. The caller hands
 * over [reference], a frame of that screen. Each candidate is switched to, sampled,
 * and judged by [BlackoutJudge]; a blackout is marked in the [tracker] and the walk
 * moves on.
 *
 * On a channel's normal tune only the server knows which feed plays. It is usually
 * the first, so that one is tried last instead of being ruled out.
 *
 * A feed with a different still picture counts as found: it may be a card before the
 * program. If it is another notice, a second press goes on from there.
 *
 * With requireMotion (the automatic check) nobody said it is a blackout, only that the
 * picture stands still. Then only a moving picture counts as found, and no feed is ruled
 * out unless it shows the same picture or does not play.
 */
class BlackoutWalker(
    private val tracker: BlackoutFeedTracker,
    private val ports: BlackoutWalkPorts,
) {
    suspend fun walk(
        channelId: String,
        feeds: List<BlackoutFeed>,
        currentFeedId: Int?,
        reference: LumaFrame,
        requireMotion: Boolean = false,
    ): BlackoutWalkResult {
        if (feeds.size < 2) return BlackoutWalkResult.NotCheckable("only one feed")
        val current = feeds.firstOrNull { it.id == currentFeedId }
        val startIndex = current?.let(feeds::indexOf) ?: 0
        fun markStart() {
            if (!requireMotion) current?.let { tracker.markBlackedOut(channelId, it.id) }
        }
        markStart()

        // Start after the playing feed and wrap, so a channel whose second feed
        // is good is reached in one step.
        val order = (1 until feeds.size).map { feeds[(startIndex + it) % feeds.size] } +
            listOfNotNull(feeds.first().takeIf { current == null })
        var candidates = order.filterNot { tracker.isBlackedOut(channelId, it.id) }
        if (candidates.isEmpty()) {
            // Everything was marked on an earlier press. Marks expire, but a
            // press should always look again rather than answer from memory.
            tracker.reset(channelId)
            markStart()
            candidates = order
        }

        val skipped = mutableListOf<BlackoutFeed>()
        current?.let { skipped += it }
        for ((i, feed) in candidates.withIndex()) {
            ports.progress(i + 1, candidates.size, feed)
            if (!ports.play(feed)) {
                tracker.markBlackedOut(channelId, feed.id)
                skipped += feed
                continue
            }
            val frames = ports.sample()
                ?: return BlackoutWalkResult.NotCheckable("could not read the picture")
            val verdict = BlackoutJudge.judge(frames, reference)
            if (requireMotion && verdict !is FrameVerdict.Blackout && BlackoutJudge.isNearlyStill(frames)) continue
            when (verdict) {
                is FrameVerdict.Blackout -> {
                    tracker.markBlackedOut(channelId, feed.id)
                    skipped += feed
                }
                FrameVerdict.Unreadable -> {
                    return BlackoutWalkResult.NotCheckable("could not read the picture")
                }
                FrameVerdict.StillUnknown, FrameVerdict.Live -> {
                    tracker.markGood(channelId, feed.id)
                    return BlackoutWalkResult.Found(feed, skipped)
                }
            }
        }
        return if (requireMotion) BlackoutWalkResult.NoneMoving else BlackoutWalkResult.AllBlackedOut(skipped)
    }
}

/** Builds the direct-play URL for one feed from the channel's own proxy URL. */
object BlackoutFeedUrl {
    private const val MARKER = "/proxy/ts/stream/"

    /**
     * Replaces the channel uuid in [channelUrl] with [hash], keeping the server
     * address, port and any query string (so a LAN/WAN-failed-over base is
     * followed). Null when [channelUrl] is not a Dispatcharr proxy stream URL.
     */
    fun forHash(channelUrl: String, hash: String): String? {
        val start = channelUrl.indexOf(MARKER)
        if (start < 0 || hash.isBlank()) return null
        val idStart = start + MARKER.length
        var idEnd = idStart
        while (idEnd < channelUrl.length && channelUrl[idEnd] != '/' && channelUrl[idEnd] != '?' &&
            channelUrl[idEnd] != '#'
        ) idEnd++
        if (idEnd == idStart) return null
        return channelUrl.substring(0, idStart) + hash + channelUrl.substring(idEnd)
    }
}
