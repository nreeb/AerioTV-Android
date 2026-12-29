package com.aeriotv.android.feature.ondemand

import com.aeriotv.android.feature.movies.MediaSortOrder

/** The inputs a built library depends on. [version] moves when the
 *  catalog behind [catalogKey] changes (a sweep page, a finished sweep). */
internal data class LibrarySpec(
    val catalogKey: String?,
    val version: Int,
    val hidden: Set<String>,
    val hiddenTitles: Set<String>,
    val genre: String?,
    val sort: MediaSortOrder,
) {
    /**
     * Whether to show the stored copy first: the first list of a catalog, while its build is still
     * to come. That build can wait for hours beside playback (LibraryBuildHold), and every page a
     * sweep stores moves [version], so a copy already shown for the same choices ([saved]) is not
     * read again: only a build changes what is stored.
     */
    fun needsSavedCopy(built: LibrarySpec?, saved: LibrarySpec?): Boolean =
        catalogKey != null && catalogKey != built?.catalogKey && saved?.copy(version = version) != this
}
