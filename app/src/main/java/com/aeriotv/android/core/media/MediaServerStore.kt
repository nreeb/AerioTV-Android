package com.aeriotv.android.core.media

import com.aeriotv.android.core.profiles.ProfileScope
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aeriotv.android.core.media.plex.PlexServer
import com.aeriotv.android.core.media.plex.PlexServerCodec
import com.aeriotv.android.core.media.state.PendingReports
import com.aeriotv.android.core.security.CredentialCipher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.mediaServerDataStore: DataStore<Preferences> by preferencesDataStore(name = "aerio_media_server")

/** What is signed in. [server] is null until one has been picked. */
data class PlexSetup(
    val accountToken: String,
    val accountName: String,
    val accountHasPass: Boolean,
    val server: PlexServer?,
    /** Keys of the libraries to show. Null means all of them. */
    val libraryKeys: Set<String>?,
)

/** The media server sign-in on this device. Tokens and addresses are encrypted at rest. */
@Singleton
class MediaServerStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cipher: CredentialCipher,
) {
    init {
        // The setting is read once; the keys below follow the active profile from then on.
        CoroutineScope(Dispatchers.IO).launch {
            MediaScope.setPerProfile(context.mediaServerDataStore.data.first()[PER_PROFILE] == true)
        }
    }

    val plex: Flow<PlexSetup?> = combine(context.mediaServerDataStore.data, MediaScope.changes) { prefs, s ->
        val token = cipher.decrypt(prefs[MediaScope.stringKey("plex_token", s)]) ?: return@combine null
        PlexSetup(
            accountToken = token,
            accountName = prefs[MediaScope.stringKey("plex_account_name", s)].orEmpty(),
            accountHasPass = prefs[MediaScope.boolKey("plex_account_pass", s)] == true,
            server = cipher.decrypt(prefs[MediaScope.stringKey("plex_server", s)])?.let(PlexServerCodec::decode),
            libraryKeys = prefs[MediaScope.setKey("plex_libraries", s)],
        )
    }.flowOn(Dispatchers.IO)

    /** When this profile's sign-in, server or libraries last changed (Unix seconds, 0 never). */
    suspend fun accountStamp(): Long = context.mediaServerDataStore.data.first()[Keys().changed] ?: 0L

    suspend fun setAccountStamp(seconds: Long) {
        val key = Keys().changed
        context.mediaServerDataStore.edit { it[key] = seconds }
    }

    /** Moves when any profile's sign-in, server or libraries change. */
    val accountStamps: Flow<String> = context.mediaServerDataStore.data
        .map { prefs -> prefs.asMap().filterKeys { it.name.startsWith(CHANGED) }.map { "${it.key.name}=${it.value}" }.sorted().joinToString() }
        .distinctUntilChanged()

    private fun now() = System.currentTimeMillis() / 1000

    /** Whether the default profile, which sets the household up, is signed in. */
    suspend fun defaultSignedIn(): Boolean =
        context.mediaServerDataStore.data.first()[MediaScope.stringKey("plex_token", "")] != null

    /** "Not Now" on the sign-in card, kept for each profile whether or not accounts are shared. */
    val promptDismissed: Flow<Boolean> = combine(context.mediaServerDataStore.data, ProfileScope.token) { prefs, token ->
        prefs[dismissedKey(token)] == true
    }.distinctUntilChanged()

    suspend fun dismissPrompt() {
        val key = dismissedKey(ProfileScope.current())
        context.mediaServerDataStore.edit { it[key] = true }
    }

    private fun dismissedKey(token: String) =
        booleanPreferencesKey("plex_prompt_dismissed" + MediaScope.suffix(perProfile = true, token = token))

    /** Whether each non-default AerioTV profile signs in to Plex on its own. Off: all share one sign-in. */
    val perProfile: Flow<Boolean> = context.mediaServerDataStore.data.map { it[PER_PROFILE] == true }

    suspend fun setPerProfile(on: Boolean) {
        context.mediaServerDataStore.edit { it[PER_PROFILE] = on }
        MediaScope.setPerProfile(on)
    }

    /**
     * Copies the signed-in account, server and library choice of the current profile to [profileIds].
     * The default profile is "" and keeps its own keys.
     */
    suspend fun applyToProfiles(profileIds: List<String>) {
        val from = MediaScope.suffixNow()
        context.mediaServerDataStore.edit { prefs ->
            val names = listOf("plex_token", "plex_account_name", "plex_server")
            for (id in profileIds) {
                val to = MediaScope.suffix(perProfile = true, token = id)
                if (to == from) continue
                names.forEach { n ->
                    val value = prefs[MediaScope.stringKey(n, from)]
                    if (value != null) prefs[MediaScope.stringKey(n, to)] = value else prefs.remove(MediaScope.stringKey(n, to))
                }
                prefs[MediaScope.boolKey("plex_account_pass", to)] = prefs[MediaScope.boolKey("plex_account_pass", from)] == true
                prefs[MediaScope.setKey("plex_libraries", from)]?.let { prefs[MediaScope.setKey("plex_libraries", to)] = it }
                    ?: prefs.remove(MediaScope.setKey("plex_libraries", to))
                prefs.remove(MediaScope.stringKey("plex_pending_reports", to))
                prefs[Keys(to).changed] = now()
            }
        }
    }

    /** A random id for this install, created on first use. Plex ties sign-ins to it. */
    suspend fun clientId(): String {
        context.mediaServerDataStore.data.first()[CLIENT_ID]?.let { return it }
        val fresh = UUID.randomUUID().toString()
        return context.mediaServerDataStore.edit { if (it[CLIENT_ID] == null) it[CLIENT_ID] = fresh }[CLIENT_ID] ?: fresh
    }

    suspend fun signIn(token: String, accountName: String, hasPass: Boolean) {
        val k = Keys()
        context.mediaServerDataStore.edit {
            it[k.token] = cipher.encrypt(token).orEmpty()
            it[k.accountName] = accountName
            it[k.accountPass] = hasPass
            it.remove(k.server)
            it.remove(k.libraries)
            it[k.changed] = now()
        }
    }

    /** Also used to refresh a server's addresses; the library choice stays for the same server. */
    suspend fun setServer(server: PlexServer) {
        val k = Keys()
        context.mediaServerDataStore.edit {
            val previous = cipher.decrypt(it[k.server])?.let(PlexServerCodec::decode)
            if (previous?.id != server.id) {
                it.remove(k.libraries)
                it[k.changed] = now()
            }
            it[k.server] = cipher.encrypt(PlexServerCodec.encode(server)).orEmpty()
        }
    }

    /** Null shows all of them. */
    suspend fun setLibraries(keys: Set<String>?) {
        val k = Keys()
        context.mediaServerDataStore.edit {
            if (keys == it[k.libraries]) return@edit
            if (keys == null) it.remove(k.libraries) else it[k.libraries] = keys
            it[k.changed] = now()
        }
    }

    /** Whether watching the playlist copy of a server title updates the server too. On by default. */
    val playlistWatch: Flow<Boolean> = context.mediaServerDataStore.data.map { it[PLAYLIST_WATCH] != false }

    suspend fun reportsPlaylistWatch(): Boolean = playlistWatch.first()

    suspend fun setReportsPlaylistWatch(enabled: Boolean) {
        context.mediaServerDataStore.edit { it[PLAYLIST_WATCH] = enabled }
    }

    /** Watch state still waiting to reach the server. */
    suspend fun pendingReports(): List<PendingReports.Report> =
        PendingReports.decode(context.mediaServerDataStore.data.first()[Keys().pending])

    suspend fun updatePending(change: (List<PendingReports.Report>) -> List<PendingReports.Report>) {
        val key = Keys().pending
        context.mediaServerDataStore.edit { it[key] = PendingReports.encode(change(PendingReports.decode(it[key]))) }
    }

    /** Keeps the install id, so signing in again does not list a second device. */
    suspend fun signOut() {
        val k = Keys()
        context.mediaServerDataStore.edit {
            it.remove(k.token)
            it.remove(k.accountName)
            it.remove(k.accountPass)
            it.remove(k.server)
            it.remove(k.libraries)
            it.remove(k.pending)
            it[k.changed] = now()
        }
    }

    /** The keys of whoever is active now, read when an edit starts. */
    private class Keys(s: String = MediaScope.suffixNow()) {
        val pending = MediaScope.stringKey("plex_pending_reports", s)
        val token = MediaScope.stringKey("plex_token", s)
        val accountName = MediaScope.stringKey("plex_account_name", s)
        val accountPass = MediaScope.boolKey("plex_account_pass", s)
        val server = MediaScope.stringKey("plex_server", s)
        val libraries = MediaScope.setKey("plex_libraries", s)
        val changed = longPreferencesKey(CHANGED + s)
    }

    private companion object {
        val CLIENT_ID = stringPreferencesKey("client_id")
        val PLAYLIST_WATCH = booleanPreferencesKey("plex_playlist_watch")
        val PER_PROFILE = booleanPreferencesKey("plex_per_profile")
        const val CHANGED = "plex_account_changed"
    }
}
