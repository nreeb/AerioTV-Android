package com.aeriotv.android.core.debug

import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Says what froze: when the main thread has not answered for [STUCK_MS], logs where it is, again each
 * second while that changes, and at the end how the time was spent (computing or waiting). Android's own
 * report comes only after 5 s with a key press waiting, and a freeze that ends leaves nothing.
 *
 * One small message a second to the main thread while the app is on screen, nothing while it is not.
 * Release builds log short names: the mapping is kept with the release run (`mapping-<version>`).
 */
object FreezeLog {
    private const val TAG = "AerioFreeze"
    private const val STUCK_MS = 2_000L
    private const val PAUSE_MS = 1_000L
    private const val MAX_PLACES = 8
    private const val FRAMES = 24

    private val gate = Object()
    private var onScreen = false
    private var started = false

    /** Call once, on the main thread. */
    fun start() {
        if (started) return
        started = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = show(true)
            override fun onStop(owner: LifecycleOwner) = show(false)
        })
        Thread(::watch, "aerio-freeze-log").apply { isDaemon = true }.start()
    }

    private fun show(now: Boolean) = synchronized(gate) { onScreen = now; gate.notifyAll() }

    private fun watch() {
        val main = Looper.getMainLooper().thread
        val handler = Handler(Looper.getMainLooper())
        while (true) {
            synchronized(gate) { while (!onScreen) gate.wait() }
            val answered = CountDownLatch(1)
            val before = MainUse.read()
            val asked = SystemClock.uptimeMillis()
            handler.post { answered.countDown() }
            if (!answered.await(STUCK_MS, TimeUnit.MILLISECONDS)) {
                val places = LinkedHashSet<String>()
                do {
                    val place = describe(main.stackTrace)
                    if (places.size < MAX_PLACES && places.add(place)) {
                        Log.w(TAG, "[FREEZE] stuck for ${SystemClock.uptimeMillis() - asked} ms, thread ${main.state}, at $place")
                    }
                } while (!answered.await(PAUSE_MS, TimeUnit.MILLISECONDS))
                Log.w(TAG, "[FREEZE] over after ${summary(SystemClock.uptimeMillis() - asked, before, MainUse.read())}")
            }
            Thread.sleep(PAUSE_MS)
        }
    }

    /** Innermost call first. The app's own calls can lie deep below Compose, so those are added after the top ones. */
    internal fun describe(stack: Array<StackTraceElement>, frames: Int = FRAMES): String {
        val top = stack.take(frames)
        val ours = stack.drop(frames).filter { it.className.startsWith("com.aeriotv.") }.take(frames)
        return (top + ours).joinToString(" < ") { "${it.className}.${it.methodName}:${it.lineNumber}" }
    }

    internal fun summary(tookMs: Long, before: MainUse?, after: MainUse?): String {
        if (before == null || after == null) return "$tookMs ms"
        return "$tookMs ms: computing ${after.cpuMs - before.cpuMs} ms, " +
            "waiting for a processor ${after.queuedMs - before.queuedMs} ms, " +
            "memory pages read from storage ${after.pagesFromStorage - before.pagesFromStorage}"
    }

    /** What the main thread has used so far, from the kernel. */
    internal data class MainUse(val cpuMs: Long, val queuedMs: Long, val pagesFromStorage: Long) {
        companion object {
            fun read(): MainUse? = runCatching {
                val dir = "/proc/self/task/${Process.myPid()}"
                parse(File("$dir/stat").readText(), File("$dir/schedstat").readText(), Os.sysconf(OsConstants._SC_CLK_TCK))
            }.getOrNull()

            /** `stat` holds the name in brackets, which may contain spaces; the fields are counted after it. */
            fun parse(stat: String, schedstat: String, ticksPerSecond: Long): MainUse {
                val f = stat.substringAfterLast(") ").split(' ')
                return MainUse(
                    cpuMs = (f[11].toLong() + f[12].toLong()) * 1000 / ticksPerSecond,
                    queuedMs = schedstat.trim().split(' ')[1].toLong() / 1_000_000,
                    pagesFromStorage = f[9].toLong(),
                )
            }
        }
    }
}
