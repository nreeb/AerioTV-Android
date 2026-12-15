package com.aeriotv.android.core.media

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aeriotv.android.core.media.plex.PlexServer
import com.aeriotv.android.core.media.plex.PlexServerCodec
import com.aeriotv.android.core.media.state.PendingReports
import com.aeriotv.android.core.security.CredentialCipher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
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
    val plex: Flow<PlexSetup?> = context.mediaServerDataStore.data.map { prefs ->
        val token = cipher.decrypt(prefs[TOKEN]) ?: return@map null
        PlexSetup(
            accountToken = token,
            accountName = prefs[ACCOUNT_NAME].orEmpty(),
            accountHasPass = prefs[ACCOUNT_PASS] == true,
            server = cipher.decrypt(prefs[SERVER])?.let(PlexServerCodec::decode),
            libraryKeys = prefs[LIBRARIES],
        )
    }.flowOn(Dispatchers.IO)

    /** A random id for this install, created on first use. Plex ties sign-ins to it. */
    suspend fun clientId(): String {
        context.mediaServerDataStore.data.first()[CLIENT_ID]?.let { return it }
        val fresh = UUID.randomUUID().toString()
        return context.mediaServerDataStore.edit { if (it[CLIENT_ID] == null) it[CLIENT_ID] = fresh }[CLIENT_ID] ?: fresh
    }

    suspend fun signIn(token: String, accountName: String, hasPass: Boolean) {
        context.mediaServerDataStore.edit {
            it[TOKEN] = cipher.encrypt(token).orEmpty()
            it[ACCOUNT_NAME] = accountName
            it[ACCOUNT_PASS] = hasPass
            it.remove(SERVER)
            it.remove(LIBRARIES)
        }
    }

    /** Also used to refresh a server's addresses; the library choice stays for the same server. */
    suspend fun setServer(server: PlexServer) {
        context.mediaServerDataStore.edit {
            val previous = cipher.decrypt(it[SERVER])?.let(PlexServerCodec::decode)
            if (previous?.id != server.id) it.remove(LIBRARIES)
            it[SERVER] = cipher.encrypt(PlexServerCodec.encode(server)).orEmpty()
        }
    }

    /** Null shows all of them. */
    suspend fun setLibraries(keys: Set<String>?) {
        context.mediaServerDataStore.edit { if (keys == null) it.remove(LIBRARIES) else it[LIBRARIES] = keys }
    }

    /** Whether watching the playlist copy of a server title updates the server too. On by default. */
    val playlistWatch: Flow<Boolean> = context.mediaServerDataStore.data.map { it[PLAYLIST_WATCH] != false }

    suspend fun reportsPlaylistWatch(): Boolean = playlistWatch.first()

    suspend fun setReportsPlaylistWatch(enabled: Boolean) {
        context.mediaServerDataStore.edit { it[PLAYLIST_WATCH] = enabled }
    }

    /** Watch state still waiting to reach the server. */
    suspend fun pendingReports(): List<PendingReports.Report> =
        PendingReports.decode(context.mediaServerDataStore.data.first()[PENDING])

    suspend fun updatePending(change: (List<PendingReports.Report>) -> List<PendingReports.Report>) {
        context.mediaServerDataStore.edit { it[PENDING] = PendingReports.encode(change(PendingReports.decode(it[PENDING]))) }
    }

    /** Keeps the install id, so signing in again does not list a second device. */
    suspend fun signOut() {
        context.mediaServerDataStore.edit {
            it.remove(TOKEN)
            it.remove(ACCOUNT_NAME)
            it.remove(ACCOUNT_PASS)
            it.remove(SERVER)
            it.remove(LIBRARIES)
            it.remove(PENDING)
        }
    }

    private companion object {
        val PENDING = stringPreferencesKey("plex_pending_reports")
        val CLIENT_ID = stringPreferencesKey("client_id")
        val TOKEN = stringPreferencesKey("plex_token")
        val ACCOUNT_NAME = stringPreferencesKey("plex_account_name")
        val ACCOUNT_PASS = booleanPreferencesKey("plex_account_pass")
        val SERVER = stringPreferencesKey("plex_server")
        val LIBRARIES = stringSetPreferencesKey("plex_libraries")
        val PLAYLIST_WATCH = booleanPreferencesKey("plex_playlist_watch")
    }
}
