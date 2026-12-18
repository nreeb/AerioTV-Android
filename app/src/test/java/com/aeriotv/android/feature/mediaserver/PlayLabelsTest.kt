package com.aeriotv.android.feature.mediaserver

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayLabelsTest {
    @Test fun thePlaylistButtonAlwaysNamesItsSource() {
        assertEquals("Play from Playlist", PlayLabels.playlist("Play"))
        assertEquals("Resume S2 E3 from Playlist", PlayLabels.playlist("Resume S2 E3"))
    }

    @Test fun theServerButtonReadsTheSameWay() {
        assertEquals("Play from Plex", PlayLabels.server(resuming = false))
        assertEquals("Resume from Plex", PlayLabels.server(resuming = true))
    }
}
