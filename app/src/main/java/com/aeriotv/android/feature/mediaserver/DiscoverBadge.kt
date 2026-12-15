package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrDownload
import com.aeriotv.android.core.media.seerr.SeerrStatus

/**
 * The note on a Discover poster: whether the title is already on the server or already asked for.
 * A title that can simply be requested has no note, so the notes that are there stand out.
 */
object DiscoverBadge {
    fun of(status: SeerrStatus, download: SeerrDownload?): String? = when (status) {
        SeerrStatus.AVAILABLE -> "Available"
        SeerrStatus.PARTIALLY_AVAILABLE -> "Partly Available"
        SeerrStatus.PENDING -> "Requested"
        SeerrStatus.PROCESSING -> if (download != null) "Downloading" else "Requested"
        else -> null
    }
}
