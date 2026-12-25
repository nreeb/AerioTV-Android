package com.aeriotv.android.feature.player

import android.os.SystemClock
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.aeriotv.android.core.data.M3UChannel
import com.aeriotv.android.core.playback.AerioExoPlayerHolder
import com.aeriotv.android.core.playback.blackout.BlackoutAutoWatch
import com.aeriotv.android.core.playback.blackout.BlackoutFeed
import com.aeriotv.android.core.playback.blackout.BlackoutFeedTracker
import com.aeriotv.android.core.playback.blackout.BlackoutFeedUrl
import com.aeriotv.android.core.playback.blackout.BlackoutPin
import com.aeriotv.android.core.playback.blackout.BlackoutWalkPorts
import com.aeriotv.android.core.playback.blackout.BlackoutWalkResult
import com.aeriotv.android.core.playback.blackout.BlackoutWalker
import com.aeriotv.android.core.playback.blackout.LumaFrame
import com.aeriotv.android.core.playback.blackout.PinnedFeedWatch
import com.aeriotv.android.core.playback.blackout.PlayerFrameGrabber
import com.aeriotv.android.feature.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Blackout check, the player's side.
 *
 * A channel can carry several feeds, and one of them may show a "not available in
 * your region" slate while another has the game. The server cannot tell: a slate
 * is a healthy stream. This walks the channel's other feeds, looks at the picture
 * of each, and stops on the first that is real programming.
 *
 * It works for every account, not just admins: each feed is played directly by its
 * stream_hash (/proxy/ts/stream/<hash>), which needs no change_stream call and
 * does not move anyone else watching the channel.
 *
 * It runs when the viewer asks, or by itself when Auto-Detect Blackouts is on, and
 * compares pictures: see [com.aeriotv.android.core.playback.blackout.BlackoutJudge].
 */
object BlackoutCheck {
    private val _offeredChannelId = MutableStateFlow<String?>(null)

    /** The channel the menu's "Blackout detected" button is offered for: set only
     *  once its feed list is known to hold two or more playable feeds. */
    val offeredChannelId: StateFlow<String?> = _offeredChannelId.asStateFlow()

    private val _busy = MutableStateFlow(false)

    /** A check is walking feeds right now. */
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val requests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** The menu button: ask the host to run a check on the playing channel. */
    fun request() {
        requests.tryEmit(Unit)
    }

    internal val requestFlow get() = requests
    internal fun offer(channelId: String?) { _offeredChannelId.value = channelId }
    internal fun setBusy(value: Boolean) { _busy.value = value }
}

/** How the player is labelled while a feed plays (lock screen / notification). */
internal class BlackoutPlayMeta(
    val title: String,
    val subtitle: String,
    val artworkUri: android.net.Uri?,
)

/** Does the work. One per player screen; lives as long as the host composable. */
internal class BlackoutRunner(
    private val exoHolder: AerioExoPlayerHolder,
    private val scope: CoroutineScope,
    private val tracker: BlackoutFeedTracker = BlackoutFeedTracker.shared,
) {
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private var clearJob: Job? = null

    @Volatile var feeds: List<BlackoutFeed> = emptyList()
    @Volatile private var running = false

    private fun say(text: String?, holdMs: Long = 0L) {
        clearJob?.cancel()
        _message.value = text
        if (text != null && holdMs > 0) {
            clearJob = scope.launch {
                delay(holdMs)
                _message.value = null
            }
        }
    }

    /** A few small frames about a second apart, or null when the picture can't be read. */
    private suspend fun sampleNow(): List<LumaFrame>? {
        val frames = ArrayList<LumaFrame>(FRAME_COUNT)
        for (i in 0 until FRAME_COUNT) {
            if (i > 0) delay(FRAME_GAP_MS)
            val bmp = PlayerFrameGrabber.grab(GRAB_WIDTH) ?: return null
            // Shrinking and grey conversion off the main thread.
            frames += withContext(Dispatchers.Default) {
                try { PlayerFrameGrabber.toLuma(bmp) } finally { bmp.recycle() }
            }
        }
        return frames
    }

    /** The feed this walk plays; null while it has not opened one. */
    private var walking: BlackoutFeed? = null

    /** Ends the walk when the viewer closed the player or went elsewhere meanwhile, and when
     *  the server refused a feed for too many connections: trying more only adds to them. */
    private fun checkStillWanted(channel: M3UChannel) {
        val feed = walking
        val here = if (feed != null) BlackoutPin.feedFor(channel.id) == feed.id
        else exoHolder.currentChannelId == channel.id
        if (!here || exoHolder.connectionLimit.value != null) throw WalkOver()
    }

    private class WalkOver : Exception()

    /** Waits until the playing source is actually showing picture. */
    private suspend fun awaitPicture(channel: M3UChannel): Boolean {
        delay(PRIME_GRACE_MS)
        val deadline = SystemClock.elapsedRealtime() + START_TIMEOUT_MS
        while (SystemClock.elapsedRealtime() < deadline) {
            checkStillWanted(channel)
            if (exoHolder.streamUnavailable.value) return false
            val ready = withContext(Dispatchers.Main.immediate) {
                exoHolder.player?.let {
                    it.playbackState == Player.STATE_READY && it.playWhenReady
                } == true
            }
            if (ready) {
                delay(SETTLE_MS)
                return true
            }
            delay(250)
        }
        return false
    }

    private inner class Ports(
        private val channel: M3UChannel,
        private val meta: BlackoutPlayMeta,
    ) : BlackoutWalkPorts {
        override suspend fun sample(): List<LumaFrame>? = sampleNow()

        override suspend fun play(feed: BlackoutFeed): Boolean {
            val source = exoHolder.currentPlayUrl?.takeIf { exoHolder.currentChannelId == channel.id }
                ?: channel.url
            val url = BlackoutFeedUrl.forHash(source, feed.hash) ?: return false
            withContext(Dispatchers.Main.immediate) {
                checkStillWanted(channel)
                walking = feed
                BlackoutPin.pin(channel.id, feed)
                exoHolder.playUrl(
                    url = url,
                    title = meta.title,
                    subtitle = meta.subtitle,
                    artworkUri = meta.artworkUri,
                    channelId = channel.id,
                )
                exoHolder.currentChannelId = channel.id
            }
            Log.i(TAG, "[BLACKOUT] playing feed ${feed.id} (${feed.name}) directly")
            return awaitPicture(channel)
        }

        override fun progress(position: Int, total: Int, feed: BlackoutFeed) {
            say("Checking feed $position of $total: ${feed.name}")
        }
    }

    /** Back to the channel's own feed, as a normal tune would play it. */
    private suspend fun restoreDefault(channel: M3UChannel, meta: BlackoutPlayMeta) {
        withContext(Dispatchers.Main.immediate) {
            checkStillWanted(channel)
            BlackoutPin.clear()
            exoHolder.playUrl(
                url = channel.url,
                title = meta.title,
                subtitle = meta.subtitle,
                artworkUri = meta.artworkUri,
                channelId = channel.id,
            )
            exoHolder.currentChannelId = channel.id
        }
    }

    /** When the automatic check may act; a walk from the button tells it too. */
    private var watch = BlackoutAutoWatch()

    /** Watches the picked feed while [watchPinned] runs. */
    private var pinnedWatch = PinnedFeedWatch()

    /** Walks the feeds, comparing each with [picture], or with what is on screen now. */
    suspend fun run(channel: M3UChannel, meta: BlackoutPlayMeta, picture: List<LumaFrame>? = null) {
        // A picked feed that stopped shows its last picture, not a notice: compare with the
        // notice from before, and do not rule that feed out.
        val earlier = notices[channel.id].takeIf {
            picture == null && BlackoutPin.isPinned(channel.id) &&
                pinnedWatch.standsStill(SystemClock.elapsedRealtime())
        }
        walk(channel, meta, picture ?: earlier, feedStopped = earlier != null)
    }

    private suspend fun walk(
        channel: M3UChannel,
        meta: BlackoutPlayMeta,
        picture: List<LumaFrame>?,
        feedStopped: Boolean,
    ) {
        val auto = picture != null
        if (running) return
        val list = feeds
        if (list.size < 2) return
        running = true
        var found = false
        BlackoutCheck.setBusy(true)
        try {
            say(
                when {
                    feedStopped -> "This feed stopped. Checking the other feeds..."
                    auto -> "The picture stands still. Checking the other feeds..."
                    else -> "Checking the picture..."
                },
            )
            val reference = picture ?: sampleNow()
            if (reference == null) {
                Log.i(TAG, "[BLACKOUT] ${channel.name}: can't read the picture to compare against")
                say("Can't read the picture right now. Try again in a moment.", 6_000L)
                return
            }
            val startFeedId = BlackoutPin.feedFor(channel.id)
            walking = list.firstOrNull { it.id == startFeedId }
            checkStillWanted(channel)
            notices[channel.id] = reference
            val ports = Ports(channel, meta)
            val result = BlackoutWalker(tracker, ports).walk(
                channelId = channel.id,
                feeds = list,
                currentFeedId = startFeedId,
                reference = reference.first(),
                requireMotion = auto,
            )
            when (result) {
                is BlackoutWalkResult.Found -> {
                    found = true
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: playing ${result.feed.name} after skipping ${result.skipped.size}")
                    say("Playing ${result.feed.name}", 5_000L)
                }
                is BlackoutWalkResult.AllBlackedOut -> {
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: every feed is blacked out, ${result.notPlaying.size} would not play")
                    restoreDefault(channel, meta)
                    say(
                        if (result.notPlaying.isEmpty()) "All streams are blacked out for this channel."
                        else "No other feed will play right now. Try again in a moment.",
                        10_000L,
                    )
                }
                BlackoutWalkResult.NoneMoving -> {
                    // Never known to be a blackout: go back to the feed the viewer was on.
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: no other feed is moving")
                    val start = list.firstOrNull { it.id == startFeedId }
                    // A stopped feed gets its minute to come back, see [watchPinned].
                    if (start == null || (!ports.play(start) && !feedStopped)) restoreDefault(channel, meta)
                    say("No other feed is playing either.", 6_000L)
                }
                is BlackoutWalkResult.NotCheckable -> {
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: not checkable (${result.reason})")
                    // Nobody asked for this look, so do not stay on a feed nobody saw.
                    if (feedStopped) list.firstOrNull { it.id == startFeedId }?.let { ports.play(it) }
                    say("Can't read the picture right now. Try again in a moment.", 6_000L)
                }
            }
        } catch (_: WalkOver) {
            Log.i(TAG, "[BLACKOUT] ${channel.name}: check ended, no longer wanted or refused")
            say(null)
        } finally {
            pinnedWatch.restart()
            watch.onWalkDone(found, SystemClock.elapsedRealtime())
            running = false
            BlackoutCheck.setBusy(false)
        }
    }

    /**
     * The automatic check: looks at the picture every ten seconds for as long as this
     * channel plays live, and lets [BlackoutAutoWatch] decide when to walk. Ends when the
     * host cancels it (another channel, the setting turned off, the player closed).
     */
    suspend fun watch(channel: M3UChannel, meta: () -> BlackoutPlayMeta) {
        val w = BlackoutAutoWatch().also { watch = it }
        var source: String? = null
        while (true) {
            delay(BlackoutAutoWatch.SAMPLE_INTERVAL_MS)
            val url = exoHolder.currentPlayUrl
            val frames = if (withContext(Dispatchers.Main.immediate) { showsLivePicture() }) sampleNow() else null
            if (frames == null || url != source) {
                source = url
                w.reset()
                continue
            }
            if (withContext(Dispatchers.Default) { w.observe(frames, SystemClock.elapsedRealtime()) }) {
                Log.i(TAG, "[BLACKOUT] auto: ${channel.name}: the picture stands still, trying the other feeds")
                run(channel, meta(), picture = frames)
            }
        }
    }

    /**
     * While a picked feed plays: when it stops, looks at the feeds that are not known to be
     * blacked out, and goes back to the channel when the feed does not return. See
     * [PinnedFeedWatch]. Ends when the host cancels it.
     */
    suspend fun watchPinned(channel: M3UChannel, meta: () -> BlackoutPlayMeta) {
        val w = PinnedFeedWatch().also { pinnedWatch = it }
        var lastPosition = -1L
        while (true) {
            delay(1_000L)
            val pinned = BlackoutPin.feedFor(channel.id)
            val p = exoHolder.player
            val failed = exoHolder.streamUnavailable.value
            val position = p?.currentPosition ?: -1L
            val moved = position != lastPosition
            lastPosition = position
            // Paused, rewound or refused for too many connections: not the feed's fault.
            val meantToStand = !exoHolder.wantsToPlay() || (!failed && exoHolder.isTimeshifting) ||
                exoHolder.connectionLimit.value != null
            val fine = pinned == null || running || meantToStand ||
                (!failed && moved && p?.playbackState == Player.STATE_READY)
            when (w.observe(fine, failed, SystemClock.elapsedRealtime(), PlayerFrameGrabber.isReady())) {
                PinnedFeedWatch.Action.NONE -> Unit
                PinnedFeedWatch.Action.TRY_OTHERS -> {
                    val earlier = notices[channel.id]
                    val others = feeds.count { it.id != pinned && !tracker.isBlackedOut(channel.id, it.id) }
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: feed $pinned stopped, $others other feed(s) to look at")
                    if (earlier != null && others > 0) walk(channel, meta(), picture = earlier, feedStopped = true)
                }
                PinnedFeedWatch.Action.BACK_TO_CHANNEL -> {
                    Log.i(TAG, "[BLACKOUT] ${channel.name}: feed $pinned did not come back, playing the channel")
                    walking = feeds.firstOrNull { it.id == pinned }
                    try {
                        restoreDefault(channel, meta())
                    } catch (_: WalkOver) {
                        continue
                    }
                    say("This feed stopped. Back to the channel.", 6_000L)
                }
            }
        }
    }

    /** Whether the player shows live picture now: not paused, rewound, buffering or audio only. */
    private fun showsLivePicture(): Boolean {
        val p = exoHolder.player ?: return false
        return !running && !exoHolder.streamUnavailable.value && !exoHolder.isTimeshifting &&
            !exoHolder.radioVideoOff && !exoHolder.audioOnly.value &&
            p.playbackState == Player.STATE_READY && p.playWhenReady
    }

    private companion object {
        /** By channel id: the notice the last check started from, for a later look at the
         *  other feeds, also after the player was closed and opened again. */
        val notices = mutableMapOf<String, List<LumaFrame>>()

        const val TAG = "AerioTrace"
        const val FRAME_COUNT = 4
        const val FRAME_GAP_MS = 700L
        const val GRAB_WIDTH = 320
        const val PRIME_GRACE_MS = 600L
        const val SETTLE_MS = 2_500L
        const val START_TIMEOUT_MS = 15_000L
    }
}

/**
 * Self-contained host for the blackout check, placed beside the live failover
 * overlay: loads the playing channel's feeds, offers the menu button when there
 * are two or more, runs a check on request or (with the setting on) by itself, and draws the status line.
 */
@Composable
fun BlackoutCheckHost(
    exoHolder: AerioExoPlayerHolder,
    channel: M3UChannel?,
    nowProgrammeTitle: String,
    isCatchup: Boolean,
    isTv: Boolean,
    onLoadChannelStreams: suspend (Int) -> List<StreamOption>,
) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val runner = remember(exoHolder) { BlackoutRunner(exoHolder, scope) }
    val settingsVm: SettingsViewModel = hiltViewModel()
    val autoEnabled by settingsVm.autoDetectBlackout.collectAsStateWithLifecycle(initialValue = false)
    val offered by BlackoutCheck.offeredChannelId.collectAsStateWithLifecycle()
    val message by runner.message.collectAsStateWithLifecycle()
    val channelNow = rememberUpdatedState(channel)
    val titleNow = rememberUpdatedState(nowProgrammeTitle)
    val loadStreams = rememberUpdatedState(onLoadChannelStreams)

    fun metaFor(ch: M3UChannel) = BlackoutPlayMeta(
        title = ch.name,
        subtitle = titleNow.value,
        artworkUri = ch.tvgLogo.takeIf { it.isNotBlank() }
            ?.let { runCatching { android.net.Uri.parse(it) }.getOrNull() },
    )

    // Load this channel's feeds; the button is offered only for two or more.
    LaunchedEffect(channel?.id, isCatchup) {
        BlackoutCheck.offer(null)
        runner.feeds = emptyList()
        val ch = channel ?: return@LaunchedEffect
        val pk = ch.dispatcharrChannelId ?: return@LaunchedEffect
        if (isCatchup || !ch.id.startsWith("disp:")) return@LaunchedEffect
        val list = runCatching { loadStreams.value(pk) }.getOrDefault(emptyList())
            .mapNotNull { s ->
                s.streamHash?.takeIf { it.isNotBlank() }
                    ?.let { BlackoutFeed(s.id, s.name.ifBlank { "Stream ${s.id}" }, it) }
            }
        if (list.size >= 2) {
            runner.feeds = list
            BlackoutCheck.offer(ch.id)
        }
    }

    // Only the offer ends here. The pin ends with the next tune, so a feed that goes on in
    // the mini player is still known as a picked feed when the player opens again.
    DisposableEffect(channel?.id) {
        onDispose { BlackoutCheck.offer(null) }
    }

    // The menu button.
    LaunchedEffect(runner) {
        BlackoutCheck.requestFlow.collect {
            val ch = channelNow.value ?: return@collect
            runner.run(ch, metaFor(ch))
        }
    }

    // The automatic check, only with the setting on and two or more feeds.
    LaunchedEffect(channel?.id, autoEnabled, offered) {
        val ch = channelNow.value ?: return@LaunchedEffect
        if (autoEnabled && offered == ch.id) runner.watch(ch) { metaFor(ch) }
    }

    // A picked feed has nobody else to move it on when it stops.
    LaunchedEffect(channel?.id, offered) {
        val ch = channelNow.value ?: return@LaunchedEffect
        if (offered == ch.id) runner.watchPinned(ch) { metaFor(ch) }
    }

    message?.let { text ->
        Box(
            modifier = Modifier.fillMaxSize().padding(top = if (isTv) 48.dp else 72.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = if (isTv) 20.sp else 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}
