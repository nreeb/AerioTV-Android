package com.aeriotv.android.core.timeshift

import java.util.concurrent.Semaphore

/**
 * Whether live video may join the Live Rewind write queue. Never waits: the caller is the thread
 * that receives the video, and a wait there holds back the picture (Sony TV, 2026-12-28).
 *
 * Once the queue is full, everything is refused until it has drained to [resumeAt] free places, so
 * a slow disk leaves one gap in the rewind buffer instead of one after every written piece.
 * Called from one thread at a time.
 */
internal class LiveAdmission(private val slots: Semaphore, private val resumeAt: Int) {
    private var skipping = false

    /** Takes a place in the queue; false when this piece is to be left out. */
    fun tryEnter(): Boolean {
        if (skipping && slots.availablePermits() < resumeAt) return false
        skipping = !slots.tryAcquire()
        return !skipping
    }
}
