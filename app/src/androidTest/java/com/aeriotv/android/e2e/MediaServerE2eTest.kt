package com.aeriotv.android.e2e

import android.view.KeyEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import com.aeriotv.android.core.media.ServerKeys
import com.aeriotv.android.core.media.server.ServerKind
import com.aeriotv.android.core.sync.SyncableMarks
import com.aeriotv.android.e2e.E2e.awaitRequest
import com.aeriotv.android.e2e.E2e.device
import com.aeriotv.android.e2e.E2e.find
import com.aeriotv.android.e2e.E2e.isTv
import com.aeriotv.android.e2e.E2e.key
import com.aeriotv.android.e2e.E2e.require
import com.aeriotv.android.e2e.E2e.requestsMatching
import com.aeriotv.android.e2e.E2e.scrollTo
import com.aeriotv.android.e2e.E2e.snap
import com.aeriotv.android.e2e.E2e.tap
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

/**
 * The media server feature end to end, on a phone or Android TV emulator, against the fake plex.tv,
 * Plex Media Server, Emby, Jellyfin, Seerr and Xtream playlist in .github/media-e2e/fake_media.py.
 *
 * Tests run in name order. The first signs in through the app's own Settings screen; every later
 * one makes sure the same setup is there (through the app's repositories) so it can run alone.
 *
 * Catalog (see fake_media.py): "The Harbour Light" (2021) and "Northern Static" (2023) are on both
 * the playlist and Plex; "Paper Planets" is on Plex only; "Riverbend Nights" is in the playlist
 * only; "Copper Canyon" is on neither (Seerr can request it); "Glass Orchard" is requested
 * (pending) and "Orbit Below" is downloading. "The Harbour Light" is also on Emby and Jellyfin,
 * "Tin Lantern" on Emby only and "Salt Marsh" on Jellyfin only. Tests before t10 use Plex alone.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class MediaServerE2eTest {

    @get:Rule
    val capture = object : TestWatcher() {
        override fun starting(description: Description) {
            E2e.testName = description.methodName
        }

        override fun failed(e: Throwable?, description: Description) {
            snap("FAILED")
        }
    }

    @Before
    fun quietStart() {
        E2e.seedPreferences()
        E2e.seedPlaylist()
    }

    // ------------------------------------------------------------------ setup

    @Test
    fun t01_setup_plexSignInAndSeerrConnect_fromSettings() {
        E2e.resetFakes()
        E2e.launch()
        snap("main")
        openMediaServerSettings()
        snap("media-server-settings")
        if (E2e.plexSignedIn()) {
            // Another test ran first in this install; the sign-in screen is already done.
            require("Signed in as")
        } else {
            tap("Sign In to Plex")
            // The fake plex.tv says the code was entered at the first check (2 s later).
            require("Signed in as", timeoutMs = 45_000)
            snap("signed-in")
            awaitRequest("plex.tv", "POST", "/api/v2/pins")
            awaitRequest("plex.tv", "GET", "/api/v2/user")
            awaitRequest("plex.tv", "GET", "/api/v2/resources")
        }
        require("Test Account")
        // The one server was picked and its libraries read.
        awaitRequest("pms", "GET", "/library/sections", 30_000)
        scrollTo("TV Shows")
        snap("libraries")

        if (E2e.seerrConnected()) {
            scrollTo("Connected")
        } else if (isTv) {
            // Typing an address with the on-screen keyboard is not worth automating; the TV run
            // connects through the app's own code and checks Settings shows it.
            E2e.seedSeerr()
        } else {
            scrollTo("Server Address")
            val field = device.findObject(By.clazz("android.widget.EditText"))
                ?: throw AssertionError("No address field for Seerr")
            field.click()
            field.text = "http://127.0.0.1:${E2e.SEERR}"
            device.pressBack() // keyboard away
            tap("Connect")
            scrollTo("Connected")
            awaitRequest("seerr", "POST", "/api/v1/auth/plex")
        }
        snap("seerr")
        assertTrue("Seerr is not connected", E2e.seerrConnected())
    }

    // ------------------------------------------------------------------ Movies / TV

    @Test
    fun t02_movies_forYou_showsPlexTitles() {
        E2e.seedAll()
        E2e.launch()
        openTab("Movies")
        openSubTab("For You")
        snap("for-you")
        // A Plex-only title and a Seerr discover row are both on For You.
        scrollTo("Paper Planets")
        snap("plex-title")
        awaitRequest("pms", "GET", "/library/sections/1/all")
    }

    @Test
    fun t03_movies_library_matchedTitleOnceAndServerOnlyTitle() {
        E2e.seedAll()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        snap("library")
        scrollTo("Riverbend Nights") // playlist only
        val playlistOnly = E2e.count("Riverbend Nights")
        scrollTo("Paper Planets") // Plex only
        val serverOnly = E2e.count("Paper Planets")
        scrollTo("The Harbour Light") // both: shown once, as one card with both sources
        snap("matched")
        val matched = E2e.count("The Harbour Light")
        assertEquals("playlist-only title cards", 1, playlistOnly)
        assertEquals("Plex-only title cards", 1, serverOnly)
        assertEquals("cards for the title on both sides", 1, matched)
        require("Plex + Playlist")
    }

    @Test
    fun t04_detail_serverOnlyTitle_badgeAndPlayFromPlex() {
        E2e.seedAll()
        E2e.resetFakes()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        openTitle("Paper Planets")
        val playLabel = require("Play from Plex", contains = true, timeoutMs = 30_000).text ?: "Play from Plex"
        snap("detail")
        require("On Plex")
        if (isTv) {
            E2e.dpadFocus(playLabel)
            key(KeyEvent.KEYCODE_DPAD_CENTER)
        } else {
            tap(playLabel)
        }
        // The player asks the fake server for the file (or a transcode of it).
        val end = System.currentTimeMillis() + 30_000
        var hit = false
        while (!hit && System.currentTimeMillis() < end) {
            hit = requestsMatching("pms", "GET", "/library/parts/104").isNotEmpty() ||
                requestsMatching("pms", "GET", "/video/:/transcode").isNotEmpty()
            Thread.sleep(500)
        }
        snap("playing")
        assertTrue("Play did not reach the fake Plex server", hit)
        device.pressBack()
    }

    @Test
    fun t05_detail_matchedTitle_showsBothSources() {
        E2e.seedAll()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        openTitle("The Harbour Light")
        // The page, not the library card behind it: a play button and the title.
        require("from Plex", contains = true, timeoutMs = 30_000)
        snap("detail")
        require("Plex + Playlist")
        assertTrue("the Library grid is still showing", find("Riverbend Nights", 1_000) == null)
    }

    @Test
    fun t06_watchlist_matchedTitle_addAndRemoveReachPlexTv_andSyncRulesHold() {
        // The detail page's Watchlist button belongs to playlist titles; for one Plex also has it
        // puts the title on the Plex watchlist too, found through the Plex catalog search.
        E2e.seedAll()
        E2e.resetFakes()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        openTitle("The Harbour Light")
        require("from Plex", contains = true, timeoutMs = 30_000)
        pressAction("Watchlist")
        awaitRequest("plex.tv", "GET", "/library/search?query=The")
        val add = awaitRequest("plex.tv", "PUT", "/actions/addToWatchlist")
        assertTrue(add.getString("path"), add.getString("path").contains("ratingKey=d900101"))
        require("On Watchlist")
        snap("on-watchlist")

        // The playlist title's row syncs; no row for a title only a server has ever does.
        val entries = runBlocking { E2e.hooks.watchlist().allOnce() }
        val outgoing = SyncableMarks.outgoing(entries).map { it.key }
        val row = entries.firstOrNull { it.title == "The Harbour Light" && it.isLive }
        assertTrue("no watchlist row for the title: ${entries.map { it.title }}", row != null)
        assertTrue("the playlist title would not sync: $outgoing", row!!.key in outgoing)
        assertTrue("a server-only row would be uploaded: $outgoing", outgoing.none { ServerKeys.isServerMark(it) })

        pressAction("On Watchlist")
        val remove = awaitRequest("plex.tv", "PUT", "/actions/removeFromWatchlist")
        assertTrue(remove.getString("path"), remove.getString("path").contains("ratingKey=d900101"))
        require("Watchlist")
        snap("off-watchlist")
    }

    // ------------------------------------------------------------------ Seerr

    @Test
    fun t07_seerr_searchAndRequestMissingTitle() {
        E2e.seedAll()
        E2e.resetFakes()
        E2e.launch()
        openTab("Movies")
        search("Copper")
        openTitle("Copper Canyon")
        require("Not on Plex yet", timeoutMs = 20_000)
        snap("seerr-title")
        pressAction("Request")
        val post = awaitRequest("seerr", "POST", "/api/v1/request")
        val body = post.getString("body")
        assertTrue(body, body.contains("900109") && body.contains("\"movie\""))
        require("Requested for Plex", timeoutMs = 20_000)
        snap("requested")
    }

    @Test
    fun t08_seerr_requestStatusShows() {
        E2e.seedAll()
        E2e.launch()
        openTab("Movies")
        // One word of the name only: the search field's own text is then not taken for the
        // result, and no space reaches the keyboard's autocorrect.
        search("Glass")
        openTitle("Glass Orchard")
        require("Requested for Plex", timeoutMs = 20_000)
        snap("pending")
        // A fresh start rather than typing over the last search.
        E2e.launch()
        openTab("Movies")
        search("Orbit")
        openTitle("Orbit Below")
        require("Downloading to Plex", timeoutMs = 20_000)
        snap("downloading")
    }

    // ------------------------------------------------------------------ continue watching

    @Test
    fun t09_continueWatching_plexOnDeckAndPartWatched() {
        E2e.seedAll()
        E2e.resetFakes()
        E2e.launch()
        openTab("TV Shows")
        openSubTab("For You")
        snap("tv-for-you")
        E2e.awaitRequest("pms", "GET", "/library/onDeck", 30_000)
        scrollTo("Continue Watching")
        scrollTo("Prairie Doctors")
        snap("on-deck")
        openTab("Movies")
        openSubTab("For You")
        scrollTo("Continue Watching")
        scrollTo("Northern Static")
        snap("movie-resume")
    }

    // ------------------------------------------------------------------ Emby and Jellyfin

    @Test
    fun t10_setup_embyAddressAndPassword_fromSettings() {
        E2e.seedAll()
        E2e.resetFakes()
        // As t01: typing with the TV's on-screen keyboard is not automated.
        if (isTv) E2e.seedUserServer(ServerKind.EMBY)
        E2e.launch()
        openMediaServerSettings()
        if (!isTv) {
            scrollTo("Sign In to Emby").click()
            typeServerAddress(E2e.EMBY)
            scrollTo(E2e.USER).click()
            typeInto(E2e.PASSWORD)
            scrollTo("Sign In").click()
        }
        scrollTo("Test Emby")
        snap("emby-signed-in")
        awaitRequest("emby", "POST", "/Users/AuthenticateByName")
        awaitRequest("emby", "GET", "/Users/user-1/Views")
        assertTrue("Emby is not signed in", E2e.signedIn(ServerKind.EMBY))
    }

    @Test
    fun t11_setup_jellyfinCode_fromSettings() {
        E2e.seedAll()
        E2e.resetFakes()
        if (isTv) E2e.seedUserServer(ServerKind.JELLYFIN)
        E2e.launch()
        openMediaServerSettings()
        if (!isTv) {
            scrollTo("Sign In to Jellyfin").click()
            typeServerAddress(E2e.JELLYFIN)
            // The fake approves its code by itself at the second check.
            awaitRequest("jellyfin", "POST", "/Users/AuthenticateWithQuickConnect", 45_000)
        }
        scrollTo("Test Jellyfin")
        snap("jellyfin-signed-in")
        awaitRequest("jellyfin", "GET", "/UserViews")
        assertTrue("Jellyfin is not signed in", E2e.signedIn(ServerKind.JELLYFIN))
    }

    @Test
    fun t12_library_everyServer_eachTitleOnce() {
        E2e.seedEveryServer()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        // Library order, so the list is only scrolled down.
        listOf("Paper Planets", "Salt Marsh", "The Harbour Light", "Tin Lantern").forEach { title ->
            scrollTo(title)
            assertEquals("cards for $title", 1, E2e.count(title))
        }
        snap("every-server")
        scrollTo("The Harbour Light")
        require("Media Server + Playlist")
    }

    @Test
    fun t13_detail_titleOnEveryServer_playsFromJellyfin() {
        E2e.seedEveryServer()
        E2e.resetFakes()
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        openTitle("The Harbour Light")
        listOf("from Playlist", "from Emby", "from Jellyfin", "from Plex").forEach { scrollTo(it, contains = true) }
        snap("detail")
        val label = scrollTo("from Jellyfin", contains = true).text ?: "Play from Jellyfin"
        if (isTv) {
            E2e.dpadFocus(label)
            key(KeyEvent.KEYCODE_DPAD_CENTER)
        } else {
            tap(label)
        }
        awaitRequest("jellyfin", "GET", "/Videos/", 30_000)
        snap("playing")
        assertTrue("another server was asked to play", requestsMatching("emby", "GET", "/Videos/").isEmpty())
        assertTrue(
            "a sign-in token was sent in an address",
            E2e.requests().none { "fake-emby-token" in it.getString("path") || "fake-jellyfin-token" in it.getString("path") },
        )
        device.pressBack()
    }

    @Test
    fun t14_jellyfinAlone_noPlaylistCopyNeeded() {
        E2e.seedEveryServer()
        E2e.signOut(ServerKind.PLEX)
        E2e.signOut(ServerKind.EMBY)
        E2e.launch()
        openTab("Movies")
        openSubTab("Library")
        openTitle("Salt Marsh")
        require("from Jellyfin", contains = true, timeoutMs = 30_000)
        snap("detail")
        require("On Jellyfin")
        assertTrue("a signed-out server still has a play button", find("Play from Plex", 1_000) == null)
        assertTrue("a signed-out server still has a play button", find("Play from Emby", 1_000) == null)
    }

    // ------------------------------------------------------------------ marking a season

    /** "Prairie Doctors" has 3 episodes a season in the playlist and 6 on Plex; Plex has season 1 watched. */
    @Test
    fun t15_seasonLongPress_marksThePlaylistsEpisodesOnPlex() {
        E2e.seedAll()
        E2e.launch()
        openTab("TV Shows")
        openSubTab("Library")
        openTitle("Prairie Doctors")
        scrollTo("Season 2")
        // What Plex has for the show is read as its page opens.
        awaitRequest("pms", "GET", "/allLeaves", 30_000)
        Thread.sleep(2_000)
        E2e.resetFakes()

        holdSeason("Season 2")
        snap("season-menu")
        choose("Mark Season 2 as Watched")
        awaitRequest("pms", "GET", "/:/scrobble")
        Thread.sleep(3_000)
        assertEquals("only the 3 episodes the playlist has", 3, requestsMatching("pms", "GET", "/:/scrobble").size)
        snap("season-watched")

        // Every episode is watched now, so the menu offers the way back, and asks first.
        holdSeason("Season 2")
        choose("Mark Season 2 as Unwatched")
        require("Clear all Season 2 progress?")
        snap("season-confirm")
        choose("Mark as Unwatched")
        awaitRequest("pms", "GET", "/:/unscrobble")
        snap("season-unwatched")
        holdSeason("Season 2")
        require("Mark Season 2 as Watched")
        choose("Cancel")
    }

    /**
     * Every title opens the same page. A show in the playlist ("Harbour Patrol"), on Plex alone ("Rink
     * Rats", 2 seasons) or on both ("Prairie Doctors") gets the season buttons and episode cards; a
     * movie on Plex alone ("Paper Planets") gets the movie page with its Watchlist button.
     */
    @Test
    fun t16_titlePage_sameForEverySource() {
        E2e.seedAll()
        E2e.launch()
        openTab("TV Shows")
        // One word of each name: the search field's own text is then not taken for the result.
        search("Patrol")
        openTitle("Harbour Patrol")
        require("Season 2", timeoutMs = 30_000)
        snap("playlist-show")
        device.pressBack()
        device.waitForIdle()

        search("Rats")
        openTitle("Rink Rats")
        require("from Plex", contains = true, timeoutMs = 30_000)
        require("Season 2", timeoutMs = 30_000)
        require("On Plex")
        snap("plex-only-show")
        // Its next episode plays from Plex.
        E2e.resetFakes()
        val playLabel = require("from Plex", contains = true).text ?: "Play S1 E1 from Plex"
        if (isTv) {
            E2e.dpadFocus(playLabel)
            key(KeyEvent.KEYCODE_DPAD_CENTER)
        } else {
            tap(playLabel)
        }
        val end = System.currentTimeMillis() + 30_000
        var hit = false
        while (!hit && System.currentTimeMillis() < end) {
            hit = requestsMatching("pms", "GET", "/library/parts/").isNotEmpty() ||
                requestsMatching("pms", "GET", "/video/:/transcode").isNotEmpty()
            Thread.sleep(500)
        }
        snap("plex-only-show-playing")
        assertTrue("Play on the show page did not reach the fake Plex server", hit)
        device.pressBack()
        device.waitForIdle()
        require("Season 2", timeoutMs = 30_000)
        device.pressBack()
        device.waitForIdle()

        search("Doctors")
        openTitle("Prairie Doctors")
        require("Season 2", timeoutMs = 30_000)
        snap("both-sources-show")
        device.pressBack()
        device.waitForIdle()

        openTab("Movies")
        search("Planets")
        openTitle("Paper Planets")
        require("Play from Plex", contains = true, timeoutMs = 30_000)
        require("Watchlist", contains = true)
        snap("plex-only-movie")
    }

    /** Long press on a season: a held finger on the phone, a held OK button on TV. */
    private fun holdSeason(label: String) {
        if (isTv) {
            E2e.dpadFocus(label)
            E2e.holdOk()
        } else {
            scrollTo(label).longClick()
        }
        device.waitForIdle()
        require(label)
    }

    /** A row of the open menu, reached with the remote on TV. */
    private fun choose(label: String) {
        require(label)
        // Longer than the menu's guard against the button's own release.
        Thread.sleep(1_000)
        if (isTv) {
            E2e.dpadFocus(label)
            key(KeyEvent.KEYCODE_DPAD_CENTER)
        } else {
            tap(label)
        }
        device.waitForIdle()
    }

    // ------------------------------------------------------------------ navigation helpers

    /** "Enter Server Address", the address of the fake on [port], "Connect". */
    private fun typeServerAddress(port: Int) {
        scrollTo("Enter Server Address").click()
        typeInto("http://127.0.0.1:$port")
        scrollTo("Connect").click()
        device.waitForIdle()
    }

    /** Types [text] into the only field on screen and puts the keyboard away. */
    private fun typeInto(text: String) {
        val field = device.wait(androidx.test.uiautomator.Until.findObject(By.clazz("android.widget.EditText")), 15_000)
            ?: throw AssertionError("No text field (${E2e.onScreenText().take(40)})")
        field.click()
        field.text = text
        Thread.sleep(500)
        if (E2e.keyboardShown()) device.pressBack()
        device.waitForIdle()
    }

    private fun openTab(tab: String) {
        if (isTv) E2e.tvTab(tab) else tap(tab)
        device.waitForIdle()
    }

    /**
     * The view tabs (For You, Library, Browse) are clickable on both phone and TV. They sit at the
     * top of the page, so on TV a page scrolled down by focus is brought back up first.
     */
    private fun openSubTab(sub: String) {
        if (isTv && find(sub, 20_000) == null) {
            key(KeyEvent.KEYCODE_DPAD_UP, 8)
            key(KeyEvent.KEYCODE_DPAD_DOWN)
        }
        tap(sub, timeoutMs = 30_000)
        Thread.sleep(1_000)
        device.waitForIdle()
    }

    private fun openMediaServerSettings() {
        openTab("Settings")
        if (isTv) {
            // The tab is reached with the D-pad; the settings list's row is clicked, since moving
            // focus down that list opens each section it passes (Search takes focus for itself).
            if (find("Media Server", 5_000) == null) key(KeyEvent.KEYCODE_DPAD_CENTER)
            snap("settings")
            tap("Media Server", timeoutMs = 10_000)
        } else {
            scrollTo("Media Server").click()
        }
        device.waitForIdle()
        E2e.waitAny(listOf("Sign In to Plex", "Signed in as"), 15_000)
            ?: run {
                snap("no-media-server-page")
                throw AssertionError("The Media Server page did not open (${E2e.onScreenText().take(40)})")
            }
    }

    private fun openTitle(title: String) {
        scrollTo(title).click()
        device.waitForIdle()
        Thread.sleep(1_000)
    }

    private fun pressAction(label: String) {
        scrollTo(label).click()
        device.waitForIdle()
    }

    /** The library's own search: the round Search button over the grid, then the field. */
    private fun search(query: String) {
        E2e.freshTree()
        val open = device.hasObject(By.clazz("android.widget.EditText").pkg("com.aeriotv.android"))
        // The search button is in the Library view's header.
        if (!open) openSubTab("Library")
        // The box says "Search movies" or "Search TV shows", after the tab it is on.
        val searchBox = { E2e.waitAny(SEARCH_BOX, 1_000)?.let { find(it, 1_000) } }
        if (!open && searchBox() == null) {
            E2e.freshTree()
            // The library's Search button is the topmost one below the TV top bar (whose own Search
            // opens app-wide search); on a phone the tab bar's Search is at the bottom.
            val button = E2e.still {
                E2e.freshTree()
                // One that changed mid-read (StaleObjectException) is skipped.
                device.findObjects(By.desc("Search"))
                    .mapNotNull { o -> runCatching { o to o.visibleBounds.top }.getOrNull() }
                    .filter { (_, top) -> !isTv || top > device.displayHeight / 8 }
                    .minByOrNull { (_, top) -> top }?.first
            }
                ?: throw AssertionError("No Search button (${E2e.onScreenText().take(40)})")
            button.click()
        }
        val editText = By.clazz("android.widget.EditText")
        // On TV a search box left open from before shows its hint but only becomes a text
        // field once it is clicked.
        val field = device.wait(androidx.test.uiautomator.Until.findObject(editText), 5_000)
            ?: E2e.still(searchBox)?.let { box ->
                box.click()
                device.wait(androidx.test.uiautomator.Until.findObject(editText), 10_000)
            }
            ?: throw AssertionError("No search field")
        field.click()
        // A search left from before is cleared first; setting over it can garble the text.
        device.findObject(By.desc("Clear search"))?.click()
        val empty = device.wait(androidx.test.uiautomator.Until.findObject(By.clazz("android.widget.EditText")), 5_000)
            ?: throw AssertionError("No search field")
        empty.text = query
        Thread.sleep(2_000)
        device.waitForIdle()
        // Put the keyboard away: a swipe over it to scroll the results would glide-type words
        // into the search ("Orbit by by by"). Back closes only the keyboard while it is up.
        if (!isTv && E2e.keyboardShown()) {
            device.pressBack()
            Thread.sleep(1_000)
            device.waitForIdle()
        }
        snap("search-$query")
    }

    private companion object {
        val SEARCH_BOX = listOf("Search movies", "Search TV shows")
    }
}
