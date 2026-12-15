package com.aeriotv.android.core.media

import android.util.Log
import com.aeriotv.android.core.data.db.dao.MediaServerDao
import com.aeriotv.android.core.data.db.entity.WatchProgressEntity
import com.aeriotv.android.core.media.state.WatchRules
import com.aeriotv.android.core.profiles.ProfileScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the media server's watch state in step with what is played here. A server title's state
 * lives on the server, so it never enters this device's progress table or its sync. A playlist
 * title the server also has keeps its local row and is reported as well.
 *
 * Only the default profile is reported: the server account is one person's.
 */
@Singleton
class MediaServerWatch @Inject constructor(
    private val repository: MediaServerRepository,
    private val library: MediaServerLibrary,
    private val dao: MediaServerDao,
) {
    private class Target(val ratingKey: String, val serverDurationMs: Long, val playlistCopy: Boolean) {
        @Volatile var lastSentMs = 0L
        @Volatile var marked = false
    }

    private class Offset(val positionMs: Long, val durationMs: Long)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sending = Mutex()
    private val targets = ConcurrentHashMap<String, Target>()
    private val offsets = ConcurrentHashMap<String, Offset>()
    /** Playlist videos the server does not have, so each is looked up once per playback. */
    private val unknown: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** A server title is about to play; remember where the server says to resume. */
    fun opening(ratingKey: String, offsetMs: Long, durationMs: Long): String {
        val videoId = ServerKeys.videoId(ratingKey)
        offsets[videoId] = Offset(offsetMs, durationMs)
        targets[videoId] = Target(ratingKey, durationMs, playlistCopy = false)
        return videoId
    }

    /** The progress row the player should resume from: [local], or the server's newer position. */
    suspend fun resume(videoId: String, local: WatchProgressEntity?): WatchProgressEntity? {
        if (ServerKeys.videoRatingKey(videoId) != null) {
            val offset = offsets[videoId]?.takeIf { it.positionMs > 0 } ?: return null
            return row(videoId, offset.positionMs, offset.durationMs)
        }
        unknown.remove(videoId)
        if (!library.connected || !isDefaultProfile()) return local
        val ratingKey = library.ratingKeyFor("m", videoId) ?: return local
        val item = dao.item(ratingKey) ?: return local
        val position = WatchRules.serverResume(item.viewOffsetMs, item.lastViewedAt, local?.updatedAt ?: 0L)
            ?: return local
        return local?.copy(positionMs = position) ?: row(videoId, position, item.durationMs)
    }

    /** A position from the player, every few seconds. */
    fun progress(videoId: String, positionMs: Long, durationMs: Long, seriesId: String?, season: Int, episode: Int) {
        if (!isDefaultProfile() || positionMs <= 0 || durationMs <= 0) return
        if (ServerKeys.videoRatingKey(videoId) != null) {
            offsets[videoId] = Offset(positionMs, durationMs)
        } else if (!library.connected || videoId in unknown) {
            return
        }
        scope.launch {
            val target = targetFor(videoId, seriesId, season, episode) ?: return@launch
            val now = System.currentTimeMillis()
            val watched = WatchRules.isWatched(positionMs, durationMs)
            if (watched && !target.marked) {
                target.marked = true
                send { client, link, token -> client.markWatched(link, token, target.ratingKey, true) }
            }
            if (now - target.lastSentMs < REPORT_EVERY_MS) return@launch
            target.lastSentMs = now
            if (!watched) report(target, "playing", positionMs, durationMs)
        }
    }

    /** The player closed. */
    fun stopped(videoId: String, positionMs: Long, durationMs: Long) {
        // A player torn down before it started has no position; sending 0 would lose the resume point.
        if (!isDefaultProfile() || positionMs <= 0 || durationMs <= 0) return
        // Dropped, so watching it again can mark it watched again.
        val target = targets.remove(videoId) ?: return
        scope.launch {
            target.lastSentMs = 0
            if (!WatchRules.isWatched(positionMs, durationMs)) report(target, "stopped", positionMs, durationMs)
        }
    }

    private suspend fun report(target: Target, state: String, positionMs: Long, durationMs: Long) {
        // A playlist copy of another length would move the server's position somewhere else.
        if (target.playlistCopy && !WatchRules.sameLength(durationMs, target.serverDurationMs)) return
        send { client, link, token ->
            client.timeline(link, token, target.ratingKey, state, positionMs, durationMs)
        }
    }

    private suspend fun send(
        call: suspend (com.aeriotv.android.core.media.plex.PlexClient, com.aeriotv.android.core.media.plex.PlexLink, String) -> Boolean,
    ) {
        // In order, so a late "playing" cannot undo a "stopped".
        sending.withLock {
            val ok = runCatching {
                val session = repository.session() ?: return
                call(session.client, session.link, session.token)
            }.getOrDefault(false)
            if (!ok) Log.w(TAG, "watch state not sent")
        }
    }

    private suspend fun targetFor(videoId: String, seriesId: String?, season: Int, episode: Int): Target? {
        targets[videoId]?.let { return it }
        ServerKeys.videoRatingKey(videoId)?.let { key ->
            return Target(key, offsets[videoId]?.durationMs ?: 0, playlistCopy = false).also { targets[videoId] = it }
        }
        val setup = repository.store.plex.first() ?: return null
        if (setup.server == null || !repository.store.reportsPlaylistWatch()) return null
        val ratingKey: String
        val durationMs: Long
        if (seriesId == null) {
            ratingKey = library.ratingKeyFor("m", videoId) ?: return null.also { unknown.add(videoId) }
            durationMs = dao.item(ratingKey)?.durationMs ?: 0
        } else {
            val show = library.ratingKeyFor("s", seriesId) ?: return null.also { unknown.add(videoId) }
            val session = repository.session() ?: return null
            val episodes = session.client.episodes(session.link, session.token, show) ?: return null
            val match = episodes.singleOrNull { it.season == season && it.episode == episode }
                ?: return null.also { unknown.add(videoId) }
            ratingKey = match.ratingKey
            durationMs = match.durationMs
        }
        return Target(ratingKey, durationMs, playlistCopy = true).also { targets[videoId] = it }
    }

    private fun row(videoId: String, positionMs: Long, durationMs: Long) = WatchProgressEntity(
        videoId = videoId, title = "", posterUrl = null, positionMs = positionMs, durationMs = durationMs,
        updatedAt = System.currentTimeMillis(),
    )

    private fun isDefaultProfile() = ProfileScope.current().isEmpty()

    private companion object {
        const val TAG = "MediaServerWatch"
        const val REPORT_EVERY_MS = 10_000L
    }
}
