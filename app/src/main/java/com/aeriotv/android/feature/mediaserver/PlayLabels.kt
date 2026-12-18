package com.aeriotv.android.feature.mediaserver

/** What a play button says, so a title page always shows where playing it will come from. */
object PlayLabels {
    fun playlist(plain: String): String = "$plain from Playlist"

    fun server(resuming: Boolean): String = if (resuming) "Resume from Plex" else "Play from Plex"

    /** A show's button on the server's side names the episode, as the playlist's does. */
    fun serverEpisode(resuming: Boolean, season: Int?, episode: Int?): String =
        "${if (resuming) "Resume" else "Play"} S${season ?: 0} E${episode ?: 0} from Plex"

    /** For a show reached from the other source: these open its episodes, they do not start one. */
    const val PLAYLIST_EPISODES = "Episodes in Playlist"
    const val SERVER_EPISODES = "Episodes on Plex"
}
