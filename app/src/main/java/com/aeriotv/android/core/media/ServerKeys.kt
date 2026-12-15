package com.aeriotv.android.core.media

/**
 * How a title only the server has is named in the library, so the screens that open a movie or a
 * show by id can tell it from a playlist one. Movies are addressed by a text id and shows by a
 * number, hence the two forms.
 */
object ServerKeys {
    private const val MOVIE = "plex:"
    private const val THUMB = "plex-thumb:"

    private const val VIDEO = "plex://"

    fun movieId(ratingKey: String): String = MOVIE + ratingKey

    /** The player's id for a server title, so its progress stays on the server. */
    fun videoId(ratingKey: String): String = VIDEO + ratingKey

    fun videoRatingKey(videoId: String): String? = videoId.takeIf { it.startsWith(VIDEO) }?.removePrefix(VIDEO)

    /** Null when the rating key is not a number, which a show cannot be listed without. */
    fun seriesId(ratingKey: String): Int? = ratingKey.toIntOrNull()?.takeIf { it > 0 }?.let { -it }

    fun movieRatingKey(movieId: String): String? = movieId.takeIf { it.startsWith(MOVIE) }?.removePrefix(MOVIE)

    fun seriesRatingKey(seriesId: Int): String? = seriesId.takeIf { it < 0 }?.let { (-it).toString() }

    fun poster(thumb: String): String = THUMB + thumb

    fun posterThumb(model: String): String? = model.takeIf { it.startsWith(THUMB) }?.removePrefix(THUMB)
}
