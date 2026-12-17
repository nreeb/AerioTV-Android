package com.aeriotv.android.feature.mediaserver

/** What a play button says, so a title page always shows where playing it will come from. */
object PlayLabels {
    /** The playlist's button: plain unless the media server has the title too. */
    fun playlist(plain: String, onServer: Boolean): String = if (onServer) "$plain from Playlist" else plain

    /** The media server's button. */
    fun server(resuming: Boolean): String = if (resuming) "Resume from Plex" else "Watch from Plex"

    fun playlistCopy(resumeWord: Boolean = false): String = if (resumeWord) "Resume from Playlist" else "Watch from Playlist"
}
