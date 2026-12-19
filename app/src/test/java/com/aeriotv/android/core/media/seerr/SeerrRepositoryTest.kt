package com.aeriotv.android.core.media.seerr

import com.aeriotv.android.core.media.MediaFixtures
import com.aeriotv.android.core.media.MediaServerStore
import com.aeriotv.android.core.media.PlexSetup
import com.aeriotv.android.core.profiles.ProfileRole
import com.aeriotv.android.core.profiles.ProfileRoles
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The request server as the app uses it: setup, choosing an address, signing in again, and caching. */
class SeerrRepositoryTest {
    private val remote = "https://seerr.example.com"
    private val home = "http://192.168.1.5:5055"

    /** Answers by address; every request is kept as "METHOD url". */
    private class Server(var answer: (method: String, url: String, cookie: String?) -> SeerrResponse?) : SeerrTransport {
        val sent = mutableListOf<String>()
        override suspend fun send(method: String, url: String, headers: Map<String, String>, json: String?, timeoutMs: Long): SeerrResponse? {
            sent += "$method $url"
            return answer(method, url, headers["Cookie"])
        }
    }

    private val setup = MutableStateFlow<SeerrSetup?>(null)
    private val plexSetup = MutableStateFlow<PlexSetup?>(PlexSetup("plex-token", "Test Account", false, null, null))
    private val store = mockk<SeerrStore>(relaxed = true).also {
        every { it.available } returns setup
        every { it.setup } returns setup
    }
    private val plexStore = mockk<MediaServerStore>(relaxed = true).also { every { it.plex } returns plexSetup }

    private fun repo(server: Server) = SeerrRepository(server, store, plexStore)

    private val signedIn = SeerrResponse(200, """{"id":1}""", "connect.sid=fresh")

    @After
    fun resetRole() = ProfileRoles.set(null)

    @Test
    fun `setup needs a Plex sign-in first`() = runBlocking {
        plexSetup.value = null
        val server = Server { _, _, _ -> signedIn }
        assertEquals(SeerrConnect.Failed("Sign in to Plex first."), repo(server).connect(remote))
        assertTrue(server.sent.isEmpty())
    }

    @Test
    fun `setup refuses addresses that are unsafe or not addresses`() = runBlocking {
        val r = repo(Server { _, _, _ -> signedIn })
        assertEquals(SeerrConnect.Failed("An address on the internet must start with https://."), r.connect("http://seerr.example.com"))
        assertEquals(SeerrConnect.Failed("That does not look like a server address."), r.connect("ftp://x"))
        assertEquals(SeerrConnect.Failed("That does not look like a server address."), r.connect("", "  "))
        assertEquals(SeerrConnect.Failed("An address on the internet must start with https://."), r.connect(remote, "http://seerr.example.com"))
        assertEquals(SeerrConnect.Failed("That does not look like a server address."), r.connect(remote, "ftp://x"))
    }

    @Test
    fun `setup signs in at the home address first and keeps both`() = runBlocking {
        val server = Server { _, _, _ -> signedIn }
        assertEquals(SeerrConnect.Ok, repo(server).connect(remote, home))
        assertEquals(listOf("POST $home/api/v1/auth/plex"), server.sent)
        coVerify { store.connect(remote, "connect.sid=fresh", home) }
    }

    @Test
    fun `setup falls back to the address that works anywhere when home does not answer`() = runBlocking {
        val server = Server { _, url, _ -> if (url.startsWith(home)) null else signedIn }
        assertEquals(SeerrConnect.Ok, repo(server).connect(remote, home))
        assertEquals(listOf("POST $home/api/v1/auth/plex", "POST $remote/api/v1/auth/plex"), server.sent)
        coVerify { store.connect(remote, "connect.sid=fresh", home) }
    }

    @Test
    fun `setup with only one address keeps no second one`() = runBlocking {
        assertEquals(SeerrConnect.Ok, repo(Server { _, _, _ -> signedIn }).connect("", home))
        coVerify { store.connect(home, "connect.sid=fresh", null) }
        assertEquals(SeerrConnect.Ok, repo(Server { _, _, _ -> signedIn }).connect(remote, "$remote/"))
        coVerify { store.connect(remote, "connect.sid=fresh", null) }
    }

    @Test
    fun `a refusal or a protection page stops setup with its own message`() = runBlocking {
        val refused = Server { _, _, _ -> SeerrResponse(403, """{"message":"Access denied"}""") }
        assertEquals(SeerrConnect.Failed("The server did not accept this Plex account."), repo(refused).connect(remote, home))
        // The server said no at home; asking again elsewhere would not change that.
        assertEquals(1, refused.sent.size)
        val blocked = Server { _, _, _ -> SeerrResponse(403, "<!DOCTYPE html>") }
        assertEquals(SeerrConnect.Failed("A protection service in front of the server blocked the sign-in."), repo(blocked).connect(remote))
        val silent = Server { _, _, _ -> null }
        assertEquals(SeerrConnect.Failed("The server cannot be reached right now."), repo(silent).connect(remote, home))
        assertEquals(2, silent.sent.size)
    }

    @Test
    fun `with no request server nothing is asked`() = runBlocking {
        val server = Server { _, _, _ -> error("no call expected") }
        val r = repo(server)
        assertNull(r.list(SeerrList.TRENDING))
        assertNull(r.search("x"))
        assertNull(r.detail(1, true))
        assertNull(r.myRequests())
        assertEquals(SeerrRequestResult.FAILED, r.request(title(1), null))
        assertTrue(server.sent.isEmpty())
    }

    @Test
    fun `every read goes to the server with the saved session`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=saved")
        val cookies = mutableSetOf<String?>()
        val server = Server { _, url, cookie ->
            cookies += cookie
            when {
                url.endsWith("/auth/me") -> SeerrResponse(200, MediaFixtures.seerr("auth-me.json"))
                "/request" in url -> SeerrResponse(200, MediaFixtures.seerr("requests.json"))
                "/search/keyword" in url -> SeerrResponse(200, MediaFixtures.seerr("keyword-search.json"))
                "/search/company" in url -> SeerrResponse(200, MediaFixtures.seerr("company-search.json"))
                url.endsWith("/movie/900111") -> SeerrResponse(200, MediaFixtures.seerr("movie-detail.json"))
                else -> SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
            }
        }
        val r = repo(server)
        assertEquals(5, r.search("orbit")!!.items.size)
        assertEquals(5, r.recommendations(900101, true)!!.items.size)
        assertEquals(207318, r.keywordId("christmas"))
        assertEquals(5, r.moviesByKeyword(207318)!!.items.size)
        assertEquals(41077, r.companyId("A24"))
        assertEquals(5, r.byBrand(Brand.networks.first(), 1)!!.items.size)
        assertEquals("Orbit Below", r.detail(900111, true)!!.title.title)
        assertEquals(5, r.myRequests()!!.size)
        assertEquals(setOf<String?>("connect.sid=saved"), cookies)
        assertTrue(server.sent.all { it.startsWith("GET $remote/api/v1/") })
    }

    @Test
    fun `an ended session is renewed once with the Plex sign-in and the call tried again`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=old")
        val server = Server { method, url, cookie ->
            when {
                method == "POST" && url.endsWith("/auth/plex") -> signedIn
                cookie == "connect.sid=old" -> SeerrResponse(401, """{"message":"Unauthorized"}""")
                else -> SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
            }
        }
        val page = repo(server).search("orbit")!!
        assertEquals(5, page.items.size)
        assertEquals(
            listOf(
                "GET $remote/api/v1/search?query=orbit&page=1",
                "GET $remote/api/v1/auth/me",
                "POST $remote/api/v1/auth/plex",
                "GET $remote/api/v1/search?query=orbit&page=1",
            ),
            server.sent,
        )
        coVerify { store.endSession() }
        coVerify { store.renewSession("connect.sid=fresh") }
    }

    @Test
    fun `a failure while still signed in is not a reason to sign in again`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=saved")
        val server = Server { _, url, _ -> if (url.endsWith("/auth/me")) SeerrResponse(200, "{}") else SeerrResponse(500, "") }
        assertNull(repo(server).search("x"))
        assertEquals(2, server.sent.size)
        coVerify(exactly = 0) { store.endSession() }
    }

    @Test
    fun `with no session it signs in first, and gives up without a Plex sign-in`() = runBlocking {
        setup.value = SeerrSetup(remote, null)
        val server = Server { method, _, _ ->
            if (method == "POST") signedIn else SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
        }
        assertEquals(5, repo(server).search("x")!!.items.size)
        assertEquals("POST $remote/api/v1/auth/plex", server.sent.first())

        plexSetup.value = null
        val none = Server { _, _, _ -> signedIn }
        assertNull(repo(none).search("x"))
        assertTrue(none.sent.isEmpty())

        plexSetup.value = PlexSetup("plex-token", "A", false, null, null)
        val refused = Server { _, _, _ -> SeerrResponse(403, "{}") }
        assertNull(repo(refused).search("x"))
    }

    @Test
    fun `the home address is used while it answers, and skipped for a minute once it does not`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=s", localUrl = home)
        var homeUp = true
        val server = Server { _, url, _ ->
            if (url.startsWith(home) && !homeUp) null else SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
        }
        val r = repo(server)
        r.search("a")
        assertEquals(listOf("GET $home/api/v1/status", "GET $home/api/v1/search?query=a&page=1"), server.sent)
        server.sent.clear()
        homeUp = false
        r.search("b")
        assertEquals(listOf("GET $home/api/v1/status", "GET $remote/api/v1/search?query=b&page=1"), server.sent)
        server.sent.clear()
        r.search("c")
        assertEquals(listOf("GET $remote/api/v1/search?query=c&page=1"), server.sent)
    }

    @Test
    fun `lists are kept for a while and the last one is shown when the server fails`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=s")
        var up = true
        val server = Server { _, url, _ ->
            when {
                !up -> null
                url.endsWith("/auth/me") -> SeerrResponse(200, "{}")
                else -> SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
            }
        }
        val r = repo(server)
        assertNull(r.cached(SeerrList.TRENDING))
        val first = r.list(SeerrList.TRENDING)!!
        assertEquals(first, r.list(SeerrList.TRENDING))
        assertEquals(1, server.sent.size)
        assertEquals(first, r.cached(SeerrList.TRENDING))
        // A Kids profile never sees what was kept.
        ProfileRoles.set(ProfileRole.Child)
        assertNull(r.cached(SeerrList.TRENDING))
        ProfileRoles.set(null)
        // Another list is read on its own; with the server gone nothing was kept for it.
        up = false
        assertNull(r.list(SeerrList.POPULAR_SHOWS))
    }

    @Test
    fun `a request sent clears the kept lists and is counted`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=s")
        var status = 201
        val server = Server { method, _, _ ->
            if (method == "POST") SeerrResponse(status, "{}") else SeerrResponse(200, MediaFixtures.seerr("discover-trending.json"))
        }
        val r = repo(server)
        r.list(SeerrList.TRENDING)
        assertEquals(SeerrRequestResult.SENT, r.request(title(900109), null))
        assertEquals(1, r.requested.value)
        r.list(SeerrList.TRENDING)
        assertEquals(3, server.sent.size)
        status = 409
        assertEquals(SeerrRequestResult.ALREADY_REQUESTED, r.request(title(900109), null))
        assertEquals(1, r.requested.value)
    }

    @Test
    fun `a request refused for an ended session is sent again after signing in`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=old")
        val server = Server { method, url, cookie ->
            when {
                url.endsWith("/auth/plex") -> signedIn
                cookie == "connect.sid=old" -> SeerrResponse(401, "{}")
                method == "POST" -> SeerrResponse(201, "{}")
                else -> SeerrResponse(200, "{}")
            }
        }
        assertEquals(SeerrRequestResult.SENT, repo(server).request(title(1, movie = false), listOf(1)))
        assertEquals(2, server.sent.count { it == "POST $remote/api/v1/request" })
    }

    @Test
    fun `a request refused while signed in fails`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=s")
        val server = Server { method, _, _ -> if (method == "POST") SeerrResponse(401, "{}") else SeerrResponse(200, "{}") }
        assertEquals(SeerrRequestResult.FAILED, repo(server).request(title(1), null))
    }

    @Test
    fun `removing the server forgets the session and what was kept`() = runBlocking {
        setup.value = SeerrSetup(remote, "connect.sid=s")
        val r = repo(Server { _, _, _ -> SeerrResponse(200, MediaFixtures.seerr("discover-trending.json")) })
        r.list(SeerrList.TRENDING)
        r.disconnect()
        assertNull(r.cached(SeerrList.TRENDING))
        coVerify { store.disconnect() }
    }

    private fun title(id: Int, movie: Boolean = true) =
        SeerrTitle(id, movie, "T", null, null, null, SeerrStatus.UNKNOWN, null)
}
