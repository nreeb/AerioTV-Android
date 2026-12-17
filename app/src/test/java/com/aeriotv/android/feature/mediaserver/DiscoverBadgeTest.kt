package com.aeriotv.android.feature.mediaserver

import com.aeriotv.android.core.media.seerr.SeerrDownload
import com.aeriotv.android.core.media.seerr.SeerrStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DiscoverBadgeTest {
    @Test fun availableAndPartlyAvailableSayWhatIsThere() {
        assertEquals("Available", DiscoverBadge.of(SeerrStatus.AVAILABLE, null))
        assertEquals("Partly Available", DiscoverBadge.of(SeerrStatus.PARTIALLY_AVAILABLE, null))
    }

    @Test fun askedForTitlesSayRequestedUntilADownloadStarts() {
        assertEquals("Requested", DiscoverBadge.of(SeerrStatus.PENDING, null))
        assertEquals("Requested", DiscoverBadge.of(SeerrStatus.PROCESSING, null))
        assertEquals("Downloading", DiscoverBadge.of(SeerrStatus.PROCESSING, SeerrDownload(100, 40)))
    }

    @Test fun aTitleThatCanBeRequestedSaysSoAndABlockedOneSaysNothing() {
        assertEquals("Request", DiscoverBadge.of(SeerrStatus.UNKNOWN, null))
        assertEquals("Request", DiscoverBadge.of(SeerrStatus.DELETED, null))
        assertNull(DiscoverBadge.of(SeerrStatus.BLOCKLISTED, null))
    }
}
