package com.aeriotv.android.core.media.seerr

import android.content.Context
import org.robolectric.RuntimeEnvironment
import com.aeriotv.android.core.media.MediaScope
import com.aeriotv.android.core.profiles.ProfileRole
import com.aeriotv.android.core.profiles.ProfileRoles
import com.aeriotv.android.core.security.CredentialCipher
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The request server's address and sign-in as stored on the device. */
@RunWith(RobolectricTestRunner::class)
class SeerrStoreTest {
    /** Marks what it "encrypts", so the test sees that everything stored went through it. */
    private val cipher = mockk<CredentialCipher>().also { c ->
        every { c.encrypt(any()) } answers { firstArg<String?>()?.let { "enc:$it" } }
        every { c.decrypt(any()) } answers { firstArg<String?>()?.removePrefix("enc:") }
    }
    private lateinit var store: SeerrStore

    @Before
    fun setUp() = runBlocking {
        MediaScope.setPerProfile(false)
        store = SeerrStore(RuntimeEnvironment.getApplication(), cipher)
        store.disconnect()
    }

    @After
    fun tearDown() = ProfileRoles.set(null)

    @Test
    fun `nothing is set up until connected`() = runBlocking {
        assertNull(store.setup.first())
        assertNull(store.available.first())
    }

    @Test
    fun `connecting keeps both addresses and the session, and the home address can be dropped`() = runBlocking {
        store.connect("https://seerr.example.com", "connect.sid=a", "http://192.168.1.5:5055")
        assertEquals(SeerrSetup("https://seerr.example.com", "connect.sid=a", "http://192.168.1.5:5055"), store.setup.first())
        store.connect("https://seerr.example.com", "connect.sid=b")
        assertEquals(SeerrSetup("https://seerr.example.com", "connect.sid=b", null), store.setup.first())
    }

    @Test
    fun `a session can be renewed or ended without losing the address`() = runBlocking {
        store.connect("https://seerr.example.com", "connect.sid=a", "http://192.168.1.5:5055")
        store.renewSession("connect.sid=new")
        assertEquals("connect.sid=new", store.setup.first()!!.session)
        store.endSession()
        assertEquals(SeerrSetup("https://seerr.example.com", null, "http://192.168.1.5:5055"), store.setup.first())
        store.disconnect()
        assertNull(store.setup.first())
    }

    @Test
    fun `a Kids profile does not see the request server`() = runBlocking {
        store.connect("https://seerr.example.com", "connect.sid=a")
        ProfileRoles.set(ProfileRole.Child)
        assertNull(store.available.first())
        assertEquals("https://seerr.example.com", store.setup.first()!!.baseUrl)
        ProfileRoles.set(null)
        assertEquals("https://seerr.example.com", store.available.first()!!.baseUrl)
    }
}
