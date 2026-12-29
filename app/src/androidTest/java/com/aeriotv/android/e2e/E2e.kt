package com.aeriotv.android.e2e

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.view.KeyEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.aeriotv.android.core.data.SourceType
import com.aeriotv.android.core.data.repository.PlaylistRepository
import com.aeriotv.android.core.media.seerr.SeerrConnect
import com.aeriotv.android.core.media.server.ServerKind
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Pattern

/**
 * Shared plumbing for the media server end-to-end tests: the fake servers (started by
 * .github/scripts/media-e2e.sh and reached through adb reverse), setting the app up through its
 * own repositories, launching it, and finding things on screen with UiAutomator.
 */
object E2e {
    const val PKG = "com.aeriotv.android"
    const val PLEX_TV = 18091
    const val PMS = 18092
    const val SEERR = 18093
    const val XTREAM = 18094
    const val EMBY = 18095
    const val JELLYFIN = 18096
    /** The one user of the fake Emby and Jellyfin servers (fake_media.py). */
    const val USER = "alex"
    const val PASSWORD = "e2e-pass"
    private const val HOST = "http://127.0.0.1"

    val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    val device: UiDevice by lazy { UiDevice.getInstance(instrumentation) }
    val app: Context get() = instrumentation.targetContext.applicationContext
    val hooks: E2eEntryPoint get() = EntryPointAccessors.fromApplication(app, E2eEntryPoint::class.java)

    val isTv: Boolean by lazy {
        app.getSystemService(UiModeManager::class.java).currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    }

    // ------------------------------------------------------------------ fake servers

    private fun http(method: String, port: Int, path: String): String {
        val c = URL("$HOST:$port$path").openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 5_000
        c.readTimeout = 10_000
        return try {
            c.inputStream.bufferedReader().readText()
        } finally {
            c.disconnect()
        }
    }

    /** Clears the request log and puts the fake watchlist and requests back as they started. */
    fun resetFakes() {
        http("POST", SEERR, "/_reset")
    }

    /** Every request the fakes have had since the last reset, oldest first. */
    fun requests(): List<JSONObject> {
        val arr = JSONArray(http("GET", SEERR, "/_log"))
        return (0 until arr.length()).map { arr.getJSONObject(it) }
    }

    fun requestsMatching(server: String, method: String, pathContains: String): List<JSONObject> =
        requests().filter {
            it.getString("server") == server && it.getString("method") == method &&
                it.getString("path").contains(pathContains)
        }

    /** Waits for a request the app should make; fails with what did arrive. */
    fun awaitRequest(server: String, method: String, pathContains: String, timeoutMs: Long = 20_000): JSONObject {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            requestsMatching(server, method, pathContains).lastOrNull()?.let { return it }
            Thread.sleep(500)
        }
        val seen = requests().filter { it.getString("server") == server }
            .joinToString("\n") { "${it.getString("method")} ${it.getString("path")}" }
        throw AssertionError("No $method $pathContains reached the fake $server. It saw:\n$seen")
    }

    // ------------------------------------------------------------------ app setup

    /** The Xtream playlist on the fake, if none is there yet. Without one the app opens on Welcome. */
    fun seedPlaylist() = runBlocking {
        val repo = hooks.playlists()
        if (repo.activePlaylist() != null) return@runBlocking
        repo.loadAndPersist(
            PlaylistRepository.SaveRequest(
                sourceType = SourceType.XtreamCodes,
                name = "E2E Playlist",
                url = "$HOST:$XTREAM",
                username = "e2e",
                password = "e2e",
            ),
        ).getOrThrow()
    }

    /** Quiet start: no splash, nothing else in the way of the first screen. */
    fun seedPreferences() = runBlocking {
        hooks.preferences().setSkipLoadingScreen(true)
    }

    fun plexSignedIn(): Boolean = runBlocking { hooks.mediaServer().store.plex.first()?.server != null }

    /** The Plex sign-in, done the way the app does it, against the fake plex.tv. */
    fun seedPlex() = runBlocking {
        val repo = hooks.mediaServer()
        if (repo.store.plex.first()?.server != null) return@runBlocking
        val client = repo.client()
        val pin = checkNotNull(client.createPin()) { "fake plex.tv gave no PIN" }
        val token = checkNotNull(client.checkPin(pin)) { "fake plex.tv gave no token" }
        val account = checkNotNull(client.account(token)) { "fake plex.tv gave no account" }
        repo.store.signIn(token, account.name, account.subscriptionActive)
        repo.store.setServer(checkNotNull(client.servers(token)).single())
    }

    fun seerrConnected(): Boolean = runBlocking { hooks.seerr().store.setup.first()?.session != null }

    fun seedSeerr() = runBlocking {
        if (hooks.seerr().store.setup.first()?.session != null) return@runBlocking
        val result = hooks.seerr().connect("$HOST:$SEERR")
        check(result == SeerrConnect.Ok) { "Seerr connect failed: $result" }
    }

    fun signedIn(kind: ServerKind): Boolean = runBlocking { hooks.mediaServer().store.account(kind).first() != null }

    /** The Emby or Jellyfin sign-in, done the way the app does it, against its fake server. */
    fun seedUserServer(kind: ServerKind) = runBlocking {
        if (signedIn(kind)) return@runBlocking
        val port = if (kind == ServerKind.EMBY) EMBY else JELLYFIN
        val ok = if (kind == ServerKind.EMBY) {
            hooks.emby().run { signIn(checkNotNull(serverAt("$HOST:$port")) { "no fake Emby" }, USER, PASSWORD) }
        } else {
            hooks.jellyfin().run { signIn(checkNotNull(serverAt("$HOST:$port")) { "no fake Jellyfin" }, USER, PASSWORD) }
        }
        check(ok) { "The fake ${kind.label} refused the sign-in" }
    }

    fun signOut(kind: ServerKind) = runBlocking {
        if (kind == ServerKind.PLEX) hooks.mediaServer().signOut() else if (signedIn(kind)) hooks.mediaServer().signOut(kind)
    }

    /** The playlist, Plex and Seerr, and no other server. */
    fun seedAll() {
        ServerKind.USER_KINDS.forEach { signOut(it) }
        seedPlexHome()
    }

    /** The playlist, all three media servers and Seerr. */
    fun seedEveryServer() {
        seedPlexHome()
        ServerKind.USER_KINDS.forEach { seedUserServer(it) }
    }

    private fun seedPlexHome() {
        seedPreferences()
        seedPlaylist()
        seedPlex()
        seedSeerr()
    }

    // ------------------------------------------------------------------ launching

    /** Starts the app afresh (a new task) and waits for the main tabs. */
    fun launch() {
        val intent = checkNotNull(app.packageManager.getLaunchIntentForPackage(PKG)
            ?: app.packageManager.getLeanbackLaunchIntentForPackage(PKG))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        app.startActivity(intent)
        device.wait(Until.hasObject(By.pkg(PKG).depth(0)), 30_000)
        // The main tabs show once the playlist is loaded.
        val tabs = waitAny(listOf("Live TV", "Movies", "Settings"), 60_000)
        check(tabs != null) { "The main screen did not open" }
        device.waitForIdle()
    }

    // ------------------------------------------------------------------ finding things

    private fun exact(text: String): BySelector = By.text(Pattern.compile(Pattern.quote(text), Pattern.CASE_INSENSITIVE))
    private fun exactDesc(text: String): BySelector = By.desc(Pattern.compile(Pattern.quote(text), Pattern.CASE_INSENSITIVE))
    private fun containing(text: String): BySelector =
        By.text(Pattern.compile(".*" + Pattern.quote(text) + ".*", Pattern.CASE_INSENSITIVE or Pattern.DOTALL))
    private fun containingDesc(text: String): BySelector =
        By.desc(Pattern.compile(".*" + Pattern.quote(text) + ".*", Pattern.CASE_INSENSITIVE or Pattern.DOTALL))

    /** The node whose text (or, failing that, description) is exactly [text]. */
    fun find(text: String, timeoutMs: Long = 15_000): UiObject2? {
        val end = System.currentTimeMillis() + timeoutMs
        do {
            freshTree()
            device.findObject(exact(text))?.let { return it }
            device.findObject(exactDesc(text))?.let { return it }
            Thread.sleep(300)
        } while (System.currentTimeMillis() < end)
        return null
    }

    /** The node whose text or description contains [text]. */
    fun findContaining(text: String, timeoutMs: Long = 15_000): UiObject2? {
        val end = System.currentTimeMillis() + timeoutMs
        do {
            freshTree()
            device.findObject(containing(text))?.let { return it }
            device.findObject(containingDesc(text))?.let { return it }
            Thread.sleep(300)
        } while (System.currentTimeMillis() < end)
        return null
    }

    fun count(text: String): Int = device.findObjects(exact(text)).size

    fun waitAny(texts: List<String>, timeoutMs: Long): String? {
        val end = System.currentTimeMillis() + timeoutMs
        do {
            freshTree()
            texts.firstOrNull { device.hasObject(exact(it)) || device.hasObject(exactDesc(it)) }?.let { return it }
            Thread.sleep(500)
        } while (System.currentTimeMillis() < end)
        return null
    }

    fun require(text: String, timeoutMs: Long = 15_000, contains: Boolean = false): UiObject2 =
        (if (contains) findContaining(text, timeoutMs) else find(text, timeoutMs))
            ?: run {
                snap("missing-${text.take(30)}")
                throw AssertionError("\"$text\" is not on screen (${onScreenText().take(60)})")
            }

    /**
     * What [look] finds, once it has stayed in the same place for [STILL_MS]. A page that is still
     * filling in moves its rows, and a tap aimed at where a row was lands beside it. Looks for at
     * most 10 s, then gives back the last one seen, so something that never rests is still tried.
     */
    fun still(look: () -> UiObject2?): UiObject2? {
        val end = System.currentTimeMillis() + 10_000
        var last: UiObject2? = null
        var place: Rect? = null
        var since = 0L
        while (System.currentTimeMillis() < end) {
            val now = look()
            val at = now?.let { o -> runCatching { o.visibleBounds }.getOrNull() }
            if (at == null || at != place) {
                place = at
                since = System.currentTimeMillis()
            } else if (System.currentTimeMillis() - since >= STILL_MS) {
                return now
            }
            if (at != null) last = now
            Thread.sleep(150)
        }
        return last
    }

    private const val STILL_MS = 600L

    fun tap(text: String, timeoutMs: Long = 15_000, contains: Boolean = false) {
        val first = require(text, timeoutMs, contains)
        (still { if (contains) findContaining(text, 0) else find(text, 0) } ?: first).click()
        device.waitForIdle()
    }

    /** Scrolls the biggest scrolling list down (then back up) until [text] shows and stands still. */
    fun scrollTo(text: String, contains: Boolean = false, maxSwipes: Int = 12): UiObject2 {
        val h = device.displayHeight
        val w = device.displayWidth
        val look = { if (contains) findContaining(text, 500) else find(text, 500) }
        // Something found in the bottom fifth may sit under the phone's floating bottom bar, where
        // a tap lands on the bar: nudge the list up a little first.
        val pick = pick@{
            look() ?: return@pick null
            val o = still { if (contains) findContaining(text, 0) else find(text, 0) } ?: return@pick null
            val y = runCatching { o.visibleBounds.centerY() }.getOrDefault(0)
            if (y < h * 4 / 5) return@pick o
            device.swipe(w / 2, h * 6 / 10, w / 2, h * 4 / 10, 30)
            Thread.sleep(400)
            device.waitForIdle()
            still(look)
        }
        pick()?.let { return it }
        for (direction in listOf(Direction.DOWN, Direction.UP)) {
            repeat(maxSwipes) {
                // A plain swipe in the middle band: clear of the phone's floating bottom bar, and
                // it moves whatever list is under it (the largest "scrollable" node can be a pager).
                if (direction == Direction.DOWN) device.swipe(w / 2, h * 7 / 10, w / 2, h * 3 / 10, 30)
                else device.swipe(w / 2, h * 3 / 10, w / 2, h * 7 / 10, 30)
                Thread.sleep(400)
                device.waitForIdle()
                pick()?.let { return it }
            }
        }
        snap("scroll-missing-${text.take(30)}")
        throw AssertionError("\"$text\" did not show after scrolling (${onScreenText().take(60)})")
    }

    /** Every piece of text on screen, for failure messages. */
    /** Whether the on-screen keyboard is up. */
    fun keyboardShown(): Boolean =
        device.executeShellCommand("dumpsys input_method").lineSequence()
            .any { it.trim().startsWith("mInputShown=true") || it.contains("mIsInputViewShown=true") }

    fun onScreenText(): List<String> = runCatching {
        device.findObjects(By.pkg(PKG)).flatMap { o ->
            runCatching { listOfNotNull(o.text, o.contentDescription) }.getOrDefault(emptyList())
        }.filter { it.isNotBlank() }.distinct()
    }.getOrDefault(emptyList())

    // ------------------------------------------------------------------ D-pad (TV)

    fun key(code: Int, times: Int = 1) {
        repeat(times) {
            device.pressKeyCode(code)
            Thread.sleep(250)
        }
        device.waitForIdle()
    }

    /** OK held down until a long press opens, then let go. */
    fun holdOk() {
        val down = android.os.SystemClock.uptimeMillis()
        fun send(action: Int, repeat: Int) = instrumentation.uiAutomation.injectInputEvent(
            KeyEvent(down, android.os.SystemClock.uptimeMillis(), action, KeyEvent.KEYCODE_DPAD_CENTER, repeat), true,
        )
        send(KeyEvent.ACTION_DOWN, 0)
        Thread.sleep(600)
        // A held button repeats.
        repeat(4) { send(KeyEvent.ACTION_DOWN, it + 1); Thread.sleep(50) }
        send(KeyEvent.ACTION_UP, 0)
        Thread.sleep(500)
        device.waitForIdle()
    }

    /**
     * Compose does not always tell accessibility that focus moved, so the cached tree can still
     * show the old node focused; drop the cache before asking (API 34+).
     */
    fun freshTree() {
        if (android.os.Build.VERSION.SDK_INT >= 34) instrumentation.uiAutomation.clearCache()
        dismissSystemDialog()
    }

    /**
     * The emulator's own "isn't responding" dialog (for the system or another app, on a busy
     * image) sits over the app and hides it from UiAutomator; answer it with Wait.
     */
    fun dismissSystemDialog() {
        val dialog = device.findObject(By.pkg("android").textContains("isn't responding")) ?: return
        snap("system-dialog")
        (device.findObject(By.pkg("android").text("Wait")) ?: device.findObject(By.text("Wait")))?.click()
            ?: dialog.let { device.pressBack() }
        device.waitForIdle()
    }

    /** Whether the focused node is, or holds, [text]. */
    fun focusedOn(text: String): Boolean {
        freshTree()
        return runCatching {
            val f = device.findObject(By.focused(true)) ?: return false
            f.text.equals(text, true) || f.contentDescription.equals(text, true) || f.hasObject(exact(text))
        }.getOrDefault(false)
    }

    /**
     * Moves focus with the D-pad toward the node showing [text] until focus rests on it: each press
     * goes the way the target lies from the focused node, along the axis it is furthest on.
     */
    fun dpadFocus(text: String, maxMoves: Int = 25) {
        repeat(maxMoves) {
            if (focusedOn(text)) return
            val target = find(text, 2_000)?.let { runCatching { it.visibleBounds }.getOrNull() } ?: run {
                snap("dpad-gone-${text.take(30)}")
                throw AssertionError("\"$text\" is not on screen (${onScreenText().take(40)})")
            }
            val focused = runCatching { device.findObject(By.focused(true))?.visibleBounds }.getOrNull()
            if (focused == null) {
                key(KeyEvent.KEYCODE_DPAD_DOWN)
                return@repeat
            }
            val dx = target.centerX() - focused.centerX()
            val dy = target.centerY() - focused.centerY()
            // Rows first, then along the row: a sideways press on the top bar would switch tabs,
            // and in a grid or a list the row is what decides where focus can go.
            key(
                when {
                    kotlin.math.abs(dy) > maxOf(focused.height(), target.height()) / 2 ->
                        if (dy > 0) KeyEvent.KEYCODE_DPAD_DOWN else KeyEvent.KEYCODE_DPAD_UP
                    dx > 0 -> KeyEvent.KEYCODE_DPAD_RIGHT
                    else -> KeyEvent.KEYCODE_DPAD_LEFT
                },
            )
        }
        if (focusedOn(text)) return
        snap("dpad-missing-${text.take(30)}")
        val focused = device.findObject(By.focused(true))
        throw AssertionError("Focus did not reach \"$text\" (on ${focused?.text ?: focused?.contentDescription} ${focused?.visibleBounds})")
    }

    /**
     * Moves focus with [direction] (a KEYCODE_DPAD_*) until it rests on [text]. Fails after
     * [maxMoves] presses.
     */
    fun dpadTo(text: String, direction: Int, maxMoves: Int = 20) {
        repeat(maxMoves) {
            if (focusedOn(text)) return
            key(direction)
        }
        if (focusedOn(text)) return
        snap("dpad-missing-${text.take(30)}")
        val focused = device.findObject(By.focused(true))
        throw AssertionError("Focus did not reach \"$text\" (on ${focused?.text ?: focused?.contentDescription})")
    }

    /**
     * On TV, selects the tab named [tab] in the top bar with the D-pad. The bar's pills are only
     * focusable and the page follows focus, so focus is walked left or right until it rests on the
     * pill (the bar also holds refresh and search buttons with no text).
     */
    fun tvTab(tab: String) {
        key(KeyEvent.KEYCODE_DPAD_UP, 6)
        repeat(14) {
            freshTree()
            // Positions are read at once: the tree changes under any object held across a press.
            // Read again when the tree changed under the read (StaleObjectException).
            val pill = (1..4).firstNotNullOfOrNull {
                // Node by node: one that changed mid-read (StaleObjectException) is skipped.
                device.findObjects(By.text(tab).pkg(PKG))
                    .mapNotNull { o -> runCatching { o.visibleBounds }.getOrNull() }
                    .firstOrNull { it.bottom < device.displayHeight / 8 }
                    ?: run { Thread.sleep(300); freshTree(); null }
            } ?: run {
                snap("no-tab-${tab.take(20)}")
                throw AssertionError("No \"$tab\" tab in the top bar (${onScreenText().take(40)})")
            }
            val focused = runCatching { device.findObject(By.focused(true))?.visibleBounds }.getOrNull()
            // On the pill itself, not on a row that merely contains it.
            if (focused != null && focused.contains(pill.centerX(), pill.centerY()) &&
                focused.width() < device.displayWidth / 6
            ) {
                // Selection follows focus after a short rest.
                Thread.sleep(2_000)
                device.waitForIdle()
                return
            }
            when {
                focused == null -> key(KeyEvent.KEYCODE_DPAD_UP)
                focused.top > device.displayHeight / 8 -> key(KeyEvent.KEYCODE_DPAD_UP)
                focused.width() >= device.displayWidth / 6 -> key(KeyEvent.KEYCODE_DPAD_RIGHT)
                focused.centerX() < pill.centerX() -> key(KeyEvent.KEYCODE_DPAD_RIGHT)
                else -> key(KeyEvent.KEYCODE_DPAD_LEFT)
            }
        }
        snap("tab-missing-${tab.take(20)}")
        throw AssertionError("Focus did not reach the \"$tab\" tab")
    }

    // ------------------------------------------------------------------ captures

    private var step = 0
    var testName: String = "setup"

    /** Screenshot and UI dump, pulled as artifacts by the workflow. */
    fun snap(label: String) {
        runCatching {
            val dir = File(app.getExternalFilesDir(null), "e2e/$testName").apply { mkdirs() }
            val name = "%02d-%s".format(++step, label.replace(Regex("[^A-Za-z0-9_-]+"), "_"))
            device.takeScreenshot(File(dir, "$name.png"))
            device.dumpWindowHierarchy(File(dir, "$name.xml"))
        }
    }
}
