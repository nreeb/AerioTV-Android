package com.aeriotv.android.core.media.share

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.MediaServerRepository
import com.aeriotv.android.core.media.requests.RequestStore
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.preferences.AppPreferences
import com.aeriotv.android.core.sync.DriveSyncWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.shareDataStore: DataStore<Preferences> by preferencesDataStore(name = "aerio_media_share")

/**
 * This device's side of [SharedSetup]: records what the person changes here and brings the device
 * in line with what arrives from another one. Arriving settings never sign anyone in: with no Plex
 * sign-in they wait, and settings says "Sign in to finish".
 */
@Singleton
class MediaServerShare @Inject constructor(
    @ApplicationContext private val context: Context,
    private val plex: MediaServerRepository,
    private val library: MediaServerLibrary,
    private val seerr: SeerrRepository,
    private val requests: RequestStore,
    private val preferences: AppPreferences,
) {
    private val lock = Mutex()

    /** Changes when the shared setup changes, here or elsewhere. */
    val document: Flow<String?> = context.shareDataStore.data.map { it[DOC] }.distinctUntilChanged()

    private suspend fun stored(): JsonObject = decode(document.first())

    private suspend fun save(doc: JsonObject) {
        context.shareDataStore.edit { it[DOC] = doc.toString() }
    }

    /** What this device would send: what it has recorded, plus anything set up before this existed. */
    suspend fun current(): JsonObject {
        var doc = stored()
        val setup = plex.store.plex.first()
        val server = setup?.server
        if (server != null && SharedSetup.PLEX !in doc) {
            val here = SharedSetup.Plex(server.id, server.name, setup.libraryKeys)
            doc = SharedSetup.with(doc, SharedSetup.PLEX, SharedSetup.plex(here, 0))
        }
        val url = seerr.store.setup.first()?.baseUrl
        if (url != null && SharedSetup.SEERR !in doc) doc = SharedSetup.with(doc, SharedSetup.SEERR, SharedSetup.seerr(url, 0))
        return doc
    }

    /** The server or its libraries were picked here. */
    suspend fun plexChanged() {
        val setup = plex.store.plex.first() ?: return
        val server = setup.server ?: return
        record(SharedSetup.PLEX, SharedSetup.plex(SharedSetup.Plex(server.id, server.name, setup.libraryKeys), now()))
    }

    suspend fun plexRemoved() = record(SharedSetup.PLEX, SharedSetup.removed(now()))

    suspend fun seerrChanged() {
        val url = seerr.store.setup.first()?.baseUrl ?: return
        record(SharedSetup.SEERR, SharedSetup.seerr(url, now()))
    }

    suspend fun seerrRemoved() = record(SharedSetup.SEERR, SharedSetup.removed(now()))

    suspend fun flagChanged(part: String, on: Boolean) = record(part, SharedSetup.flag(on, now()))

    private suspend fun record(part: String, value: JsonObject) {
        lock.withLock { save(SharedSetup.with(current(), part, value)) }
        // Dispatcharr Sync watches the document; Google Drive is told.
        if (preferences.syncMasterEnabled.first()) DriveSyncWorker.enqueueOneShotPush(context)
    }

    /**
     * Takes in a document from another device and applies the parts that changed. Returns true when
     * this device holds something newer than [remote], which should then be sent back.
     */
    suspend fun receive(remote: JsonObject): Boolean = lock.withLock {
        val before = current()
        val merged = SharedSetup.merge(before, remote)
        if (stored() != merged) save(merged)
        val changed = merged.keys.filter { merged[it] != before[it] }.toSet()
        if (changed.isNotEmpty()) apply(merged, changed)
        merged != remote
    }

    /** After signing in to Plex here: take up what was waiting for it. */
    suspend fun applyWaiting() = lock.withLock {
        val doc = stored()
        // A removal recorded before this sign-in has nothing to do with it.
        val parts = setOf(SharedSetup.PLEX, SharedSetup.SEERR).filterNot { SharedSetup.isRemoved(doc, it) }.toSet()
        apply(doc, parts)
    }

    private suspend fun apply(doc: JsonObject, parts: Set<String>) {
        runCatching {
            if (SharedSetup.PLEX in parts) applyPlex(doc)
            if (SharedSetup.SEERR in parts) applySeerr(doc)
            if (SharedSetup.NOTIFY in parts) SharedSetup.flagOf(doc, SharedSetup.NOTIFY)?.let { requests.setNotify(it) }
            if (SharedSetup.PLAYLIST_WATCH in parts) {
                SharedSetup.flagOf(doc, SharedSetup.PLAYLIST_WATCH)?.let { plex.store.setReportsPlaylistWatch(it) }
            }
        }.onFailure {
            if (it is kotlinx.coroutines.CancellationException) throw it
            Log.w(TAG, "shared setup not applied: ${it.javaClass.simpleName}")
        }
    }

    private suspend fun applyPlex(doc: JsonObject) {
        val setup = plex.store.plex.first() ?: return
        if (SharedSetup.isRemoved(doc, SharedSetup.PLEX)) {
            seerr.disconnect()
            plex.signOut()
            library.clear()
            return
        }
        val wanted = SharedSetup.plexOf(doc) ?: return
        if (setup.server?.id != wanted.serverId) {
            // Only a server this account can see is taken.
            val server = plex.client().servers(setup.accountToken)?.firstOrNull { it.id == wanted.serverId } ?: return
            plex.store.setServer(server)
        }
        plex.store.setLibraries(wanted.libraries)
    }

    private suspend fun applySeerr(doc: JsonObject) {
        val here = seerr.store.setup.first()
        if (SharedSetup.isRemoved(doc, SharedSetup.SEERR)) {
            if (here != null) seerr.disconnect()
            return
        }
        val url = SharedSetup.seerrUrl(doc) ?: return
        if (here?.baseUrl != url && plex.store.plex.first() != null) seerr.connect(url)
    }

    private fun decode(text: String?): JsonObject =
        text?.let { runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull() } ?: JsonObject(emptyMap())

    private fun now() = System.currentTimeMillis() / 1000

    private companion object {
        const val TAG = "MediaServerShare"
        val DOC = stringPreferencesKey("document")
    }
}
