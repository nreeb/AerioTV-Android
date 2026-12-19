package com.aeriotv.android.core.media

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.aeriotv.android.core.media.requests.ReadyBoard
import com.aeriotv.android.core.media.requests.RequestStore
import com.aeriotv.android.core.media.requests.RequestedTitle
import com.aeriotv.android.core.media.seerr.SeerrSetup
import com.aeriotv.android.core.media.seerr.SeerrStore
import com.aeriotv.android.core.media.testing.MediaTesting
import com.aeriotv.android.core.media.testing.MediaTesting.activateProfile
import com.aeriotv.android.core.profiles.ProfileRole
import com.aeriotv.android.core.profiles.ProfileRoles
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** The Seerr, request board and Continue Watching stores: sealed values, per-profile keys, clearing. */
class SmallStoresTest {
    private val ds = MediaTesting.dataStore()

    @Before fun setUp() {
        MediaTesting.resetGlobals()
        MediaScope.setPerProfile(false)
    }

    @After fun tearDown() = MediaTesting.resetGlobals()

    private fun raw(name: String) = runBlocking { ds.data.first()[stringPreferencesKey(name)] }

    // SeerrStore

    @Test fun seerrConnectSealsAddressAndSession() = runBlocking {
        val store = SeerrStore(ds, MediaTesting.cipher())
        assertNull(store.setup.first())
        store.connect("https://seerr.example.com", "connect.sid=abc", "http://192.168.1.5:5055")
        assertEquals(SeerrSetup("https://seerr.example.com", "connect.sid=abc", "http://192.168.1.5:5055"), store.setup.first())
        assertEquals(MediaTesting.ENC + "connect.sid=abc", raw("seerr_session"))
        assertEquals(MediaTesting.ENC + "https://seerr.example.com", raw("seerr_url"))
        assertEquals(MediaTesting.ENC + "http://192.168.1.5:5055", raw("seerr_local_url"))
    }

    @Test fun seerrConnectWithoutAHomeAddressDropsTheOldOne() = runBlocking {
        val store = SeerrStore(ds, MediaTesting.cipher())
        store.connect("https://a", "s", "http://10.0.0.2")
        store.connect("https://b", "s2")
        assertEquals(SeerrSetup("https://b", "s2", null), store.setup.first())
    }

    @Test fun seerrSessionEndsAndRenewsKeepingTheAddresses() = runBlocking {
        val store = SeerrStore(ds, MediaTesting.cipher())
        store.connect("https://a", "s1", "http://10.0.0.2")
        store.endSession()
        assertEquals(SeerrSetup("https://a", null, "http://10.0.0.2"), store.setup.first())
        store.renewSession("s2")
        assertEquals(SeerrSetup("https://a", "s2", "http://10.0.0.2"), store.setup.first())
        store.disconnect()
        assertNull(store.setup.first())
        assertNull(raw("seerr_local_url"))
    }

    @Test fun seerrIsHiddenFromAKidsProfileButNotFromSettings() = runBlocking {
        val store = SeerrStore(ds, MediaTesting.cipher())
        store.connect("https://a", "s")
        assertEquals("https://a", store.available.first()!!.baseUrl)
        ProfileRoles.set(ProfileRole.Child)
        assertNull(store.available.first())
        assertEquals("https://a", store.setup.first()!!.baseUrl)
    }

    @Test fun seerrIsKeptPerProfileWhenEachHasItsOwnAccount() = runBlocking {
        val store = SeerrStore(ds, MediaTesting.cipher())
        store.connect("https://default", "s")
        MediaScope.setPerProfile(true)
        activateProfile("p")
        assertNull(store.setup.first())
        store.connect("https://mine", "s")
        assertEquals("https://mine", store.setup.first()!!.baseUrl)
        activateProfile("")
        assertEquals("https://default", store.setup.first()!!.baseUrl)
    }

    // RequestStore

    @Test fun boardIsEmptyThenEditedThenCleared() = runBlocking {
        val store = RequestStore(ds)
        assertEquals(ReadyBoard(), store.board.first())
        val title = RequestedTitle(1, true, "Dune")
        store.edit { it.copy(waiting = setOf(title.key), ready = listOf(title)) }
        assertEquals(ReadyBoard(setOf("movie:1"), listOf(title)), store.board.first())
        store.clearBoard()
        assertEquals(ReadyBoard(), store.board.first())
    }

    @Test fun anUnreadableBoardStartsOver() = runBlocking {
        val store = RequestStore(ds)
        ds.edit { it[stringPreferencesKey("ready_board")] = "{not json" }
        assertEquals(ReadyBoard(), store.board.first())
    }

    @Test fun aBoardFromANewerBuildKeepsWhatItKnows() = runBlocking {
        val store = RequestStore(ds)
        ds.edit { it[stringPreferencesKey("ready_board")] = """{"waiting":["tv:2"],"future":1}""" }
        assertEquals(setOf("tv:2"), store.board.first().waiting)
    }

    @Test fun notifyIsOnUntilTurnedOffAndKeptPerProfile() = runBlocking {
        val store = RequestStore(ds)
        assertTrue(store.notify.first())
        store.setNotify(false)
        assertFalse(store.notify.first())
        MediaScope.setPerProfile(true)
        activateProfile("p")
        assertTrue(store.notify.first())
        store.edit { it.copy(waiting = setOf("x")) }
        activateProfile("")
        assertTrue(store.board.first().waiting.isEmpty())
    }

    // ServerContinueStore

    @Test fun hiddenTitlesAreKeptAndCleared() = runBlocking {
        val store = ServerContinueStore(ds)
        assertTrue(store.hidden.first().isEmpty())
        store.hide("m:1", 100)
        store.hide("s:2", 200)
        assertEquals(mapOf("m:1" to 100L, "s:2" to 200L), store.hidden.first())
        store.hide("m:1", 300)
        assertEquals(300L, store.hidden.first()["m:1"])
        store.clear()
        assertTrue(store.hidden.first().isEmpty())
    }

    @Test fun hiddenTitlesAreReadAsNothingWhenUnreadable() = runBlocking {
        val store = ServerContinueStore(ds)
        ds.edit { it[stringPreferencesKey("hidden")] = "[1,2" }
        assertTrue(store.hidden.first().isEmpty())
    }

    @Test fun hiddenTitlesFollowTheProfileWithItsOwnAccount() = runBlocking {
        val store = ServerContinueStore(ds)
        store.hide("m:1", 1)
        MediaScope.setPerProfile(true)
        activateProfile("p")
        assertTrue(store.hidden.first().isEmpty())
        activateProfile("")
        assertEquals(setOf("m:1"), store.hidden.first().keys)
    }
}
