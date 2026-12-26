package com.aeriotv.android.feature.ondemand

import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveSeasonTest {
    private val seasons = linkedSetOf(0, 1, 2, 3)

    @Test
    fun `the first season shows until the watch history arrives, then the one being watched`() {
        assertEquals(1, activeSeason(seasons, picked = null, watching = 1))
        assertEquals(3, activeSeason(seasons, picked = null, watching = 3))
    }

    @Test
    fun `a picked season stays when the watch history changes`() {
        assertEquals(2, activeSeason(seasons, picked = 2, watching = 1))
        assertEquals(2, activeSeason(seasons, picked = 2, watching = 3))
    }

    @Test
    fun `a season the show does not have is passed over`() {
        assertEquals(3, activeSeason(seasons, picked = 9, watching = 3))
        assertEquals(1, activeSeason(seasons, picked = null, watching = 9))
        assertEquals(0, activeSeason(setOf(0), picked = null, watching = null))
        assertEquals(0, activeSeason(emptySet(), picked = null, watching = null))
    }
}
