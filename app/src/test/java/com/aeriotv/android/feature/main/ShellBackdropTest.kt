package com.aeriotv.android.feature.main

import com.aeriotv.android.feature.player.ExoWindowState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The TV shell paints its own background only over a player window that sits under it. */
class ShellBackdropTest {

    @Test fun nothingUnderTheShellMeansNoSecondFill() {
        assertFalse(ShellBackdrop.paintsOwnBackground(ExoWindowState.Mode.Hidden))
        // The corner mini floats above the NavHost.
        assertFalse(ShellBackdrop.paintsOwnBackground(ExoWindowState.Mode.Mini))
    }

    @Test fun aPlayerWindowUnderTheShellIsCovered() {
        assertTrue(ShellBackdrop.paintsOwnBackground(ExoWindowState.Mode.Fullscreen))
        assertTrue(ShellBackdrop.paintsOwnBackground(ExoWindowState.Mode.Tile))
    }

    @Test fun everyModeIsDecided() {
        assertEquals(4, ExoWindowState.Mode.values().size)
    }
}
