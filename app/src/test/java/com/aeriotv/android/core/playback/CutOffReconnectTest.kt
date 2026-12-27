package com.aeriotv.android.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The numbers are from the emulator runs of 2026-12-27: cut off at 0, connected again after 4 s. */
class CutOffReconnectTest {
    private val cutOff = CutOffReconnect()

    /** Seconds after the cut at which the app asks, when the watchdog looks once a second. */
    private fun asks(prime: Long = 4_000, bytes: Long = 0, waiting: Boolean = true, canWalk: Boolean = false) =
        (4L..53L).filter { cutOff.shouldAsk(prime, it * 1_000, bytes, waiting, canWalk) }

    @Test fun asksThreeTimesWhileTheConnectionIsSilent() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(listOf(19L, 30L, 41L), asks())
    }

    @Test fun theLastQuestionEndsBeforeTheChannelIsCalledUnavailable() {
        assertTrue(CutOffReconnect.ASK_AT_MS.last() + SecondConnection.ASK_FOR_MS < 50_000)
        CutOffReconnect.ASK_AT_MS.toList().zipWithNext { a, b -> assertTrue(b - a > SecondConnection.ASK_FOR_MS) }
    }

    @Test fun aChannelThatIsOnlyStartingIsNotAskedFor() {
        assertEquals(emptyList<Long>(), asks())
        cutOff.onReconnect(4_000, hadPlayed = false)
        assertEquals(emptyList<Long>(), asks())
    }

    @Test fun anyByteMeansTheServerIsThere() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(emptyList<Long>(), asks(bytes = 188))
        assertFalse(cutOff.isSilent(4_000, 188))
        assertTrue(cutOff.isSilent(4_000, 0))
    }

    @Test fun aPausedPlayerAndATuneThatCanWalkAreLeftAlone() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(emptyList<Long>(), asks(waiting = false))
        assertEquals(emptyList<Long>(), asks(canWalk = true))
    }

    @Test fun aLaterTuneIsATuneOfItsOwn() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        assertEquals(emptyList<Long>(), asks(prime = 5_000))
        assertFalse(cutOff.isSilent(5_000, 0))
    }

    @Test fun theReloadAfterAGoodAnswerDoesNotAskAgain() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        cutOff.onReconnect(20_000, hadPlayed = false)
        assertEquals(emptyList<Long>(), asks(prime = 20_000))
    }

    @Test fun aSecondCutOffIsAskedForAgain() {
        cutOff.onReconnect(4_000, hadPlayed = true)
        asks()
        cutOff.onReconnect(5_000, hadPlayed = true)
        assertEquals(listOf(20L, 31L, 42L), asks(prime = 5_000))
    }
}
