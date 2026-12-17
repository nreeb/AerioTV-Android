package com.aeriotv.android.core.media.plex

/** A sign-in code to enter at plex.tv/link. */
data class PlexPin(val id: Long, val code: String)

data class PlexAccount(val name: String, val subscriptionActive: Boolean)

/** One address a server can be reached at. */
data class PlexConnection(val uri: String, val local: Boolean, val relay: Boolean)

/** A server visible to the account. [accessToken] is specific to this server. */
data class PlexServer(
    val id: String,
    val name: String,
    val owned: Boolean,
    val accessToken: String,
    val connections: List<PlexConnection>,
)

enum class PlexLibraryType { MOVIE, SHOW }

data class PlexLibrary(val key: String, val title: String, val type: PlexLibraryType)

enum class PlexItemType { MOVIE, SHOW, EPISODE }

/**
 * A movie, show or episode. [partKey] is the server path of the file to play, present on movies
 * and episodes.
 */
data class PlexItem(
    val ratingKey: String,
    val type: PlexItemType,
    val title: String,
    val year: Int?,
    val thumb: String?,
    val summary: String?,
    val partKey: String?,
    val season: Int?,
    val episode: Int?,
    val tmdbId: String? = null,
    val durationMs: Long = 0,
    /** Where this account stopped; 0 when not part way through. */
    val viewOffsetMs: Long = 0,
    val viewCount: Int = 0,
    /** When this account last played it, in seconds. */
    val lastViewedAt: Long = 0,
    /** For an episode: the show it belongs to. */
    val showKey: String? = null,
    val showTitle: String? = null,
    val showThumb: String? = null,
    /** When the server added it, in seconds. */
    val addedAt: Long = 0,
)

data class PlexPage(val items: List<PlexItem>, val totalSize: Int)
