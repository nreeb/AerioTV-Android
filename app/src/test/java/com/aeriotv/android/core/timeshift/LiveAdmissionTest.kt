package com.aeriotv.android.core.timeshift

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.Semaphore

class LiveAdmissionTest {
    private val slots = Semaphore(8)
    private val live = LiveAdmission(slots, resumeAt = 4)

    @Test
    fun `everything is taken while there is room`() {
        assertTrue((1..8).all { live.tryEnter() })
    }

    @Test(timeout = 5_000)
    fun `a full queue refuses at once instead of waiting`() {
        repeat(8) { live.tryEnter() }
        repeat(100) { assertFalse(live.tryEnter()) }
    }

    @Test
    fun `a slow disk leaves one gap, not one per written piece`() {
        repeat(8) { live.tryEnter() }
        assertFalse(live.tryEnter()) // the gap begins with the first piece refused
        val taken = (1..6).map { slots.release().let { _ -> live.tryEnter() } }
        // Refused until four places are free, then taken again.
        assertEquals(listOf(false, false, false, true, true, true), taken)
    }

    @Test
    fun `a refused piece takes no place`() {
        repeat(8) { live.tryEnter() }
        live.tryEnter()
        slots.release(8)
        assertEquals(8, slots.availablePermits())
    }
}
