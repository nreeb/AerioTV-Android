package com.aeriotv.android.core.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerKeysTest {
    @Test fun serverIdsRoundTrip() {
        assertEquals("42", ServerKeys.movieRatingKey(ServerKeys.movieId("42")))
        assertEquals("42", ServerKeys.seriesRatingKey(ServerKeys.seriesId("42")!!))
        assertEquals("/library/x", ServerKeys.posterThumb(ServerKeys.poster("/library/x")))
    }

    @Test fun playlistIdsAreNotServerIds() {
        assertNull(ServerKeys.movieRatingKey("2f1c9a3e-uuid"))
        assertNull(ServerKeys.seriesRatingKey(7))
        assertNull(ServerKeys.posterThumb("https://example.com/p.jpg"))
        assertNull(ServerKeys.seriesId("abc"))
    }
}
