package com.aeriotv.android.core.media.requests

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import org.robolectric.RuntimeEnvironment
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Telling the person a request arrived: a notification on a phone, nothing of the kind on a TV. */
@RunWith(RobolectricTestRunner::class)
class ReadyNotifierTest {
    private val app = RuntimeEnvironment.getApplication()
    private val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val titles = listOf(RequestedTitle(1, true, "Glass Orchard"), RequestedTitle(2, false, "Frontier Radio", posterPath = "/p.png"))

    @Test
    fun `a phone gets one notification per title`() {
        ReadyNotifier(app).notify(titles)
        val posted = shadowOf(manager).allNotifications
        assertEquals(2, posted.size)
        assertEquals(setOf("Glass Orchard", "Frontier Radio"), posted.map { it.extras.getString("android.title") }.toSet())
        assertTrue(posted.all { it.extras.getString("android.text") == "Ready to watch" })
        assertEquals("ready_to_watch", posted.first().channelId)
    }

    @Test
    fun `nothing arrived means no notification`() {
        ReadyNotifier(app).notify(emptyList())
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    @Test
    fun `no notification when they are turned off`() {
        shadowOf(manager).setNotificationsEnabled(false)
        ReadyNotifier(app).notify(titles)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    @Test
    fun `a TV uses its home row instead of notifications`() = runBlocking {
        shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_LEANBACK, true)
        val notifier = ReadyNotifier(app)
        notifier.notify(titles)
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
        // No home screen provider here: the row update must not fail.
        notifier.syncHome(titles)
        notifier.syncHome(emptyList())
    }

    @Test
    fun `a phone has no home row to update`() = runBlocking {
        ReadyNotifier(app).syncHome(titles)
    }
}
