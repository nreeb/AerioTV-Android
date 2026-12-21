package com.aeriotv.android.core.update

import org.junit.Assert.assertEquals
import org.junit.Test

class AppVersionTest {
    @Test fun aReleaseIsShownByTheNameItHasOnGitHub() {
        assertEquals("0.5.15-87", AppVersion.label("0.5.15", 87, 75))
        assertEquals("the updater compares the same name", UpdateChecker.localVersion("0.5.15", 87), AppVersion.label("0.5.15", 87, 75))
    }

    @Test fun aLocalBuildHasNoReleaseNumber() = assertEquals("0.5.15 (75)", AppVersion.label("0.5.15", 0, 75))
}
