package com.aeriotv.android.feature.mediaserver

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayLabelsTest {
    @Test fun thePlaylistButtonNamesItselfOnlyWhenThereIsAChoice() {
        assertEquals("Play", PlayLabels.playlist("Play", onServer = false))
        assertEquals("Resume from Playlist", PlayLabels.playlist("Resume", onServer = true))
    }

    @Test fun theServerButtonAlwaysSaysPlex() {
        assertEquals("Watch from Plex", PlayLabels.server(resuming = false))
        assertEquals("Resume from Plex", PlayLabels.server(resuming = true))
    }
}
