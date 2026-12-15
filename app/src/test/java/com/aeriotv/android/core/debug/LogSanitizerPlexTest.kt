package com.aeriotv.android.core.debug

import org.junit.Assert.assertFalse
import org.junit.Test

class LogSanitizerPlexTest {
    @Test
    fun `plex token is removed from a header line and a query`() {
        assertFalse(LogSanitizer.redact("X-Plex-Token: s3cretvalue").contains("s3cretvalue"))
        assertFalse(LogSanitizer.redact("GET https://h/library?X-Plex-Token=s3cretvalue&a=1").contains("s3cretvalue"))
    }
}
