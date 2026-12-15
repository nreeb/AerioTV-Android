package com.aeriotv.android.core.media.seerr

import com.aeriotv.android.core.media.MediaServerStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SeerrConnect {
    data object Ok : SeerrConnect
    data class Failed(val message: String) : SeerrConnect
}

/**
 * The request server, when one is set up. With none, every call returns at once without touching the
 * network. The sign-in is the Plex account's, and is renewed with it when the server ends a session.
 */
@Singleton
class SeerrRepository @Inject constructor(
    private val transport: SeerrTransport,
    val store: SeerrStore,
    private val plex: MediaServerStore,
) {
    private data class Cached(val page: SeerrPage, val atMs: Long)

    private val cache = HashMap<SeerrList, Cached>()

    private val _requested = MutableStateFlow(0)
    /** Counts requests made here, so screens showing a status read it again. */
    val requested = _requested.asStateFlow()

    suspend fun connect(typed: String): SeerrConnect {
        val token = plex.plex.first()?.accountToken
            ?: return SeerrConnect.Failed("Sign in to Plex first.")
        val url = when (val address = SeerrAddress.parse(typed)) {
            is SeerrAddress.Ok -> address.baseUrl
            SeerrAddress.NeedsHttps -> return SeerrConnect.Failed("An address on the internet must start with https://.")
            SeerrAddress.Invalid -> return SeerrConnect.Failed("That does not look like a server address.")
        }
        return when (val result = SeerrClient(transport, url).signIn(token)) {
            is SeerrSignIn.Ok -> {
                forget()
                store.connect(url, result.session)
                SeerrConnect.Ok
            }
            SeerrSignIn.Refused -> SeerrConnect.Failed("The server did not accept this Plex account.")
            SeerrSignIn.Blocked -> SeerrConnect.Failed("A protection service in front of the server blocked the sign-in.")
            SeerrSignIn.Unreachable -> SeerrConnect.Failed("The server cannot be reached right now.")
        }
    }

    suspend fun disconnect() {
        forget()
        store.disconnect()
    }

    /** The last list read, however old. Never calls the server. */
    fun cached(list: SeerrList): SeerrPage? = synchronized(cache) { cache[list]?.page }

    suspend fun list(list: SeerrList): SeerrPage? {
        synchronized(cache) { cache[list] }
            ?.takeIf { System.currentTimeMillis() - it.atMs < STALE_MS }
            ?.let { return it.page }
        val page = signedIn { client, session -> client.list(list, session) } ?: return cached(list)
        synchronized(cache) { cache[list] = Cached(page, System.currentTimeMillis()) }
        return page
    }

    suspend fun search(query: String): SeerrPage? = signedIn { client, session -> client.search(query, session) }

    suspend fun detail(tmdbId: Int, isMovie: Boolean): SeerrDetail? =
        signedIn { client, session -> client.detail(tmdbId, isMovie, session) }

    suspend fun myRequests(): List<SeerrRequestItem>? = signedIn { client, session -> client.myRequests(session) }

    suspend fun request(title: SeerrTitle, seasons: List<Int>?): SeerrRequestResult {
        val result = signedIn { client, session ->
            client.request(title.tmdbId, title.isMovie, seasons, session)
                .takeIf { it != SeerrRequestResult.SIGNED_OUT }
        } ?: SeerrRequestResult.FAILED
        if (result == SeerrRequestResult.SENT) {
            forget()
            _requested.value++
        }
        return result
    }

    private fun forget() = synchronized(cache) { cache.clear() }

    /**
     * Runs [call] with the current session, signing in again once if the server has ended it.
     * [call] returns null to say it did not work.
     */
    private suspend fun <T> signedIn(call: suspend (SeerrClient, String) -> T?): T? {
        val setup = store.setup.first() ?: return null
        val client = SeerrClient(transport, setup.baseUrl)
        val session = setup.session
        if (session != null) {
            call(client, session)?.let { return it }
            if (!client.signedOut(session)) return null
            store.endSession()
        }
        val token = plex.plex.first()?.accountToken ?: return null
        val fresh = (client.signIn(token) as? SeerrSignIn.Ok)?.session ?: return null
        store.connect(setup.baseUrl, fresh)
        return call(client, fresh)
    }

    private companion object {
        const val STALE_MS = 15 * 60_000L
    }
}
