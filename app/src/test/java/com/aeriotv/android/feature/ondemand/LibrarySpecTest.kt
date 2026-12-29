package com.aeriotv.android.feature.ondemand

import com.aeriotv.android.feature.movies.MediaSortOrder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrarySpecTest {
    private val spec = LibrarySpec("a", 1, emptySet(), emptySet(), null, MediaSortOrder.entries.first())

    @Test
    fun `the first list of a catalog shows the stored copy`() = assertTrue(spec.needsSavedCopy(built = null, saved = null))

    @Test
    fun `new pages while the build waits do not read it again`() =
        assertFalse(spec.copy(version = 9).needsSavedCopy(built = null, saved = spec))

    @Test
    fun `another choice or another catalog does`() {
        assertTrue(spec.copy(genre = "Comedy").needsSavedCopy(built = null, saved = spec))
        assertTrue(spec.copy(sort = MediaSortOrder.entries.last()).needsSavedCopy(built = null, saved = spec))
        assertTrue(spec.copy(hidden = setOf("x")).needsSavedCopy(built = null, saved = spec))
        assertTrue(spec.copy(catalogKey = "b").needsSavedCopy(built = spec, saved = spec))
    }

    @Test
    fun `not once the catalog is built, nor without one`() {
        assertFalse(spec.copy(genre = "Comedy").needsSavedCopy(built = spec, saved = null))
        assertFalse(spec.copy(catalogKey = null).needsSavedCopy(built = null, saved = null))
    }
}
