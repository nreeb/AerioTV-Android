package com.aeriotv.android.core.media.plex

/** How a server is currently being reached. */
enum class PlexRoute { LOCAL, REMOTE, RELAY }

/** Decisions about reaching a server and what it will allow. */
object PlexAccess {
    fun route(connection: PlexConnection): PlexRoute = when {
        connection.relay -> PlexRoute.RELAY
        connection.local -> PlexRoute.LOCAL
        else -> PlexRoute.REMOTE
    }

    /** Best first: home network, then direct over the internet, then Plex's relay. */
    fun preferred(connections: List<PlexConnection>): List<PlexConnection> =
        connections.sortedWith(compareBy<PlexConnection> { route(it).ordinal }.thenBy { !it.uri.startsWith("https://") })

    /**
     * What to tell the user about watching away from home. Plex decides at play time; this is
     * advice only and never blocks playback.
     */
    fun awayFromHomeNote(serverHasPass: Boolean, accountHasPass: Boolean): String = when {
        serverHasPass -> "Watching away from home is included with this server's Plex Pass."
        accountHasPass -> "Watching away from home should work with your Plex subscription."
        else -> "Watching away from home needs a Plex Pass or Remote Watch Pass. Watching at home works."
    }

    fun routeLabel(route: PlexRoute): String = when (route) {
        PlexRoute.LOCAL -> "Home network"
        PlexRoute.REMOTE -> "Over the internet"
        PlexRoute.RELAY -> "Plex relay (lower quality)"
    }
}
