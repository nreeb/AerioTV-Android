package com.aeriotv.android.core.media

import com.aeriotv.android.core.media.plex.PlexClient
import com.aeriotv.android.core.media.plex.PlexEndpoints
import com.aeriotv.android.core.media.plex.PlexLink
import com.aeriotv.android.core.media.plex.PlexTransport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** A server that answered, ready for requests. */
data class PlexSession(val client: PlexClient, val link: PlexLink, val token: String, val setup: PlexSetup)

/**
 * The media server connection. Nothing here runs until a screen asks for it, so a user who has not
 * signed in pays nothing.
 */
@Singleton
class MediaServerRepository @Inject constructor(
    val store: MediaServerStore,
    private val transport: PlexTransport,
    private val endpoints: PlexEndpoints,
) {
    private val mutex = Mutex()
    private var cached: Pair<String, PlexLink>? = null

    suspend fun client(): PlexClient = PlexClient(transport, endpoints, store.clientId())

    /**
     * Null when not signed in, no server is picked, or the server cannot be reached. With
     * [reconnect] the addresses are tried again, for after the network changed.
     */
    suspend fun session(reconnect: Boolean = false): PlexSession? = mutex.withLock {
        val setup = store.plex.first() ?: return null
        var server = setup.server ?: return null
        val client = client()
        var link = cached?.takeIf { !reconnect && it.first == server.id }?.second
        if (link == null) {
            link = client.connect(server)
            if (link == null) {
                // The server's addresses may have changed since it was picked.
                val fresh = client.servers(setup.accountToken)?.firstOrNull { it.id == server.id }
                if (fresh != null && fresh != server) {
                    link = client.connect(fresh)
                    if (link != null) {
                        store.setServer(fresh)
                        server = fresh
                    }
                }
            }
        }
        val connected = link ?: return null
        cached = server.id to connected
        return PlexSession(client, connected, server.accessToken, setup.copy(server = server))
    }

    suspend fun signOut() = mutex.withLock {
        cached = null
        store.signOut()
    }
}
