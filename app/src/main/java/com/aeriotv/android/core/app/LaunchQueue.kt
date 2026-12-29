package com.aeriotv.android.core.app

import android.util.Log
import com.aeriotv.android.core.playback.PlaybackActivityTracker
import com.aeriotv.android.core.playback.PlaybackYield
import kotlinx.coroutines.delay

/**
 * One line for the heavy work Aerio starts by itself, and one log line for each piece of it.
 *
 * On a Sony TV (2 GB, 7,800 channels, 127,500 movies) the stored guide, the channel list, both
 * libraries and the saved artwork all ran together after a launch (2026-12-28), and the menu
 * skipped up to 94 frames. On TVs where [oneAtATime] is set the pieces take turns, in the order of
 * [Work]. Elsewhere they run as before and are only timed.
 *
 * Never waits for a turn: work somebody is waiting for ([run]'s `wanted`), and the guide on
 * screen ([Place]). Work asked for by hand and first loads do not come here at all.
 */
object LaunchQueue {
    private const val TAG = "AerioLaunch"
    private const val POLL_MS = 250L

    /** A piece that hangs must not keep the others waiting for good. */
    const val MAX_WAIT_FOR_TURN_MS = 5 * 60_000L

    /** In the order the pieces take their turns. */
    enum class Work(val label: String) {
        STORED_GUIDE("stored guide"),
        CHANNELS("channel list"),
        GUIDE("guide download"),
        STORE_GUIDE("guide store"),
        SHOWS("show list"),
        MOVIES("movie list"),
        ARTWORK("saved artwork"),
        GUIDE_CLEANUP("guide cleanup"),
        HOME_ROW("home row"),
    }

    /** Set at launch on low-memory TVs, like EpgSweepGate.holdWhileViewing. */
    @Volatile var oneAtATime = false

    /** Milliseconds on a clock that only goes forward. Tests replace it. */
    internal var now: () -> Long = { System.nanoTime() / 1_000_000 }

    private class Ticket(val work: Work, val number: Long, val mustWait: () -> Boolean, val wanted: () -> Boolean) {
        /** Since when only its turn is missing, or null while playback holds it. */
        var readySince: Long? = null
    }

    private val lock = Any()
    private val waiting = ArrayList<Ticket>()
    private val running = ArrayList<Work>()
    private var tickets = 0L

    /**
     * Runs [work] when [mustWait] is false and it is its turn; [wanted] work does not wait for a
     * turn. Work stopped because [mustWait] became true gives up its turn and starts over later,
     * so it must leave nothing half done. [onHold] is told whether running work was stopped.
     */
    suspend fun <T : Any> run(
        what: Work,
        mustWait: () -> Boolean = { false },
        wanted: () -> Boolean = { false },
        onHold: (stopped: Boolean) -> Unit = {},
        work: suspend () -> T,
    ): T {
        val askedAt = now()
        var ranMs = 0L
        var stops = 0
        val ticket = synchronized(lock) { Ticket(what, tickets++, mustWait, wanted).also { waiting += it } }
        try {
            while (true) {
                var holdTold = stops > 0
                if (holdTold) onHold(true)
                while (!tryStart(ticket)) {
                    if (!holdTold && mustWait()) {
                        holdTold = true
                        onHold(false)
                    }
                    delay(POLL_MS)
                }
                val startedAt = now()
                val result = try {
                    PlaybackYield.unlessStopped(mustWait, work)
                } finally {
                    ranMs += now() - startedAt
                    synchronized(lock) { running -= what }
                }
                if (result != null) return result
                stops++
                synchronized(lock) { waiting += ticket }
            }
        } finally {
            synchronized(lock) { waiting -= ticket }
            log("${what.label} ended: ran $ranMs ms, waited ${now() - askedAt - ranMs} ms, stopped $stops times")
        }
    }

    /** Suspends while a piece runs or could run now. For long work done in small steps, between two steps. */
    suspend fun awaitIdle() {
        if (!oneAtATime) return
        val since = now()
        while (now() - since < MAX_WAIT_FOR_TURN_MS) {
            if (synchronized(lock) { running.isEmpty() && waiting.none { !it.mustWait() } }) return
            delay(POLL_MS)
        }
    }

    /** Work that is on screen: it never waits, and the others wait for it. Always [finish] it. */
    class Place {
        private var work: Work? = null
        private var startedAt = 0L

        fun start(what: Work) {
            finish()
            work = what
            startedAt = now()
            synchronized(lock) { logStart(what, 0L); running += what }
        }

        fun finish() {
            val what = work ?: return
            work = null
            synchronized(lock) { running -= what }
            log("${what.label} ended: ran ${now() - startedAt} ms, waited 0 ms, stopped 0 times")
        }
    }

    private fun tryStart(ticket: Ticket): Boolean = synchronized(lock) {
        if (ticket.mustWait()) {
            ticket.readySince = null
            return false
        }
        val readySince = ticket.readySince ?: now().also { ticket.readySince = it }
        val waited = now() - readySince
        val itsTurn = !oneAtATime || ticket.wanted() || waited >= MAX_WAIT_FOR_TURN_MS ||
            (running.isEmpty() && waiting.none { it !== ticket && isBefore(it, ticket) && !it.mustWait() })
        if (!itsTurn) return false
        logStart(ticket.work, waited)
        waiting -= ticket
        ticket.readySince = null
        running += ticket.work
        true
    }

    private fun isBefore(a: Ticket, b: Ticket): Boolean =
        if (a.work != b.work) a.work < b.work else a.number < b.number

    private fun logStart(what: Work, waitedMs: Long) {
        val beside = running.joinToString { it.label }.ifEmpty { "nothing" }
        log("${what.label} started: waited $waitedMs ms for its turn, beside $beside")
    }

    private fun log(line: String) {
        Log.i(TAG, "[LAUNCH-JOB] $line, playing=${PlaybackActivityTracker.isPlaybackActive}")
    }
}
