package com.aeriotv.android.core.media.requests

import android.app.Application
import android.content.pm.PackageManager
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.seerr.SeerrSetup
import com.aeriotv.android.core.media.seerr.SeerrStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** When requests are checked, who is told, and whether the background check stays scheduled. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class RequestWatcherTest {
    private val app = RuntimeEnvironment.getApplication()
    private val setup = MutableStateFlow<SeerrSetup?>(SeerrSetup("https://seerr.test", "connect.sid=s"))
    private val seerrStore = mockk<SeerrStore>().also { every { it.setup } returns setup }
    private val seerr = mockk<SeerrRepository>().also {
        every { it.store } returns seerrStore
        every { it.requested } returns MutableStateFlow(0)
    }
    private val ready = RequestedTitle(1, true, "Glass Orchard", readyAtMs = 5)
    private val board = MutableStateFlow(ReadyBoard(ready = listOf(ready)))
    private val notify = MutableStateFlow(true)
    private val store = mockk<RequestStore>(relaxed = true).also {
        every { it.notify } returns notify
        coEvery { it.setNotify(any()) } coAnswers { notify.value = firstArg() }
    }
    private val repository = mockk<RequestRepository>(relaxed = true).also {
        every { it.board } returns board
        coEvery { it.check() } returns listOf(ready)
        coEvery { it.waiting() } returns true
    }
    private val notifier = mockk<ReadyNotifier>(relaxed = true)
    private val watcher = RequestWatcher(app, repository, seerr, store, notifier)

    @Before
    fun setUp() {
        if (!WorkManager.isInitialized()) WorkManager.initialize(app, Configuration.Builder().build())
        WorkManager.getInstance(app).cancelAllWork().result.get()
        WorkManager.getInstance(app).pruneWork().result.get()
    }

    private fun scheduled(): Boolean = WorkManager.getInstance(app).getWorkInfosForUniqueWork("request_check").get()
        .any { it.state == WorkInfo.State.ENQUEUED }

    @Test
    fun `with no request server nothing is checked`() = runBlocking {
        setup.value = null
        watcher.checkNow()
        coVerify(exactly = 0) { repository.check() }
        coVerify(exactly = 0) { notifier.syncHome(any()) }
    }

    @Test
    fun `arrivals are told and the background check stays on while something is waited for`() = runBlocking {
        watcher.checkNow()
        coVerify { notifier.syncHome(listOf(ready)) }
        coVerify { notifier.notify(listOf(ready)) }
        assertTrue(scheduled())
        coEvery { repository.waiting() } returns false
        watcher.checkNow()
        assertTrue(!scheduled())
    }

    @Test
    fun `with notifications off nobody is told and nothing runs in the background`() = runBlocking {
        notify.value = false
        watcher.checkNow()
        coVerify { notifier.syncHome(emptyList()) }
        coVerify(exactly = 0) { notifier.notify(any()) }
        assertTrue(!scheduled())
    }

    @Test
    fun `a failed check tells nothing new`() = runBlocking {
        coEvery { repository.check() } throws IllegalStateException("boom")
        watcher.checkNow()
        coVerify { notifier.notify(emptyList()) }
    }

    @Test
    fun `turning notifications off checks again`() = runBlocking {
        watcher.setNotify(false)
        withTimeout(5_000) { while (notify.value) delay(10) }
        withTimeout(5_000) { while (scheduled()) delay(20) }
        coVerify { store.setNotify(false) }
    }

    @Test
    fun `dismissing updates the home row`() = runBlocking {
        watcher.dismiss("movie:1")
        coVerify { repository.dismiss("movie:1") }
        coVerify { notifier.syncHome(listOf(ready)) }
    }

    @Test
    fun `a fresh answer is not asked for again`() = runBlocking {
        every { repository.checkedAtMs } returns System.currentTimeMillis()
        watcher.checkIfStale()
        delay(200)
        coVerify(exactly = 0) { repository.check() }
        every { repository.checkedAtMs } returns 0L
        watcher.checkIfStale()
        withTimeout(5_000) { while (!scheduled()) delay(20) }
        coVerify { repository.check() }
    }

    @Test
    fun `removing the request server clears what was kept`() = runBlocking {
        watcher.start()
        watcher.start()
        delay(300)
        setup.value = null
        withTimeout(5_000) {
            while (runCatching { coVerify { repository.forget() } }.isFailure) delay(20)
        }
        coVerify { notifier.syncHome(emptyList()) }
        assertNull(watcher.banner.value)
    }

    @Test
    fun `the background job runs a check`() = runBlocking {
        val worker = RequestCheckWorker(app, mockk<WorkerParameters>(relaxed = true), watcher)
        assertEquals(androidx.work.ListenableWorker.Result.success(), worker.doWork())
        coVerify { repository.check() }
        setup.value = null
        // A failing check still reports success, so the schedule is not backed off.
        every { seerrStore.setup } throws IllegalStateException("boom")
        assertEquals(androidx.work.ListenableWorker.Result.success(), worker.doWork())
    }

    @Test
    fun `on a TV in front, an arrival shows a banner`() = runBlocking {
        shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_LEANBACK, true)
        watcher.start()
        androidx.lifecycle.ProcessLifecycleOwner.get().let { owner ->
            (owner.lifecycle as androidx.lifecycle.LifecycleRegistry).handleLifecycleEvent(androidx.lifecycle.Lifecycle.Event.ON_START)
        }
        withTimeout(20_000) { while (watcher.banner.value == null) delay(50) }
        assertEquals("Glass Orchard is ready to watch", watcher.banner.value)
    }
}
