package com.aeriotv.android.core.update

import org.junit.Assert.assertEquals
import org.junit.Test

/** Release names are X.Y.Z-N, where N is the CI run that built the APK. */
class UpdateVersionTest {
    private fun offered(remote: String, buildNumber: Int) =
        UpdateChecker.isNewer(remote, UpdateChecker.localVersion("0.5.15", buildNumber))

    @Test
    fun ciBuildTakesALaterBuild() {
        assertEquals(true, offered("0.5.15-14", 11))
        assertEquals(true, offered("0.5.15-100", 99))
        assertEquals(true, offered("0.5.16-1", 14))
    }

    @Test
    fun ciBuildIgnoresItsOwnAndOlderBuilds() {
        assertEquals(false, offered("0.5.15-14", 14))
        assertEquals(false, offered("0.5.15-11", 14))
        assertEquals(false, offered("0.5.15", 14))
        assertEquals(false, offered("0.5.14-99", 14))
    }

    @Test
    fun localBuildOnlyTakesANewerBaseVersion() {
        assertEquals(false, offered("0.5.15-14", 0))
        assertEquals(true, offered("0.5.16-15", 0))
    }
}
