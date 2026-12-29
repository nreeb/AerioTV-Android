package com.aeriotv.android.feature.ondemand

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryBuildHoldTest {
    @Test
    fun `only staying on a library page or the Multiview picker goes ahead`() {
        assertFalse(LibraryBuildHold.wanted(shownForMs = null, pickerOpen = false))
        assertFalse(LibraryBuildHold.wanted(shownForMs = 0, pickerOpen = false))
        assertFalse(LibraryBuildHold.wanted(shownForMs = LibraryBuildHold.VISIT_MS - 1, pickerOpen = false))
        assertTrue(LibraryBuildHold.wanted(shownForMs = LibraryBuildHold.VISIT_MS, pickerOpen = false))
        assertTrue(LibraryBuildHold.wanted(shownForMs = null, pickerOpen = true))
    }
}
