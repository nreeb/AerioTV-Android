package com.aeriotv.android.core.update

import org.junit.Assert.assertEquals
import org.junit.Test

/** A release may carry an install profile beside its one APK; an update never depends on it. */
class UpdateProfileAssetTest {
    private fun asset(name: String, size: Long = 32_000, state: String = "uploaded", scheme: String = "https") =
        UpdateChecker.GithubAsset(name, size, state, "$scheme://example.test/$name")

    private val apk = asset("AerioTV-1.apk", 14_000_000)

    private fun offer(vararg assets: UpdateChecker.GithubAsset, sdk: Int = 34) =
        UpdateChecker().offer(UpdateChecker.GithubRelease("v1", assets = assets.toList()), "1", sdk)

    private fun profileOf(vararg assets: UpdateChecker.GithubAsset, sdk: Int = 34) =
        (offer(*assets, sdk = sdk) as UpdateChecker.Outcome.UpdateAvailable).info.profileUrl

    @Test
    fun theProfileIsOfferedWithTheApk() =
        assertEquals("https://example.test/AerioTV-1.dm", profileOf(apk, asset("AerioTV-1.dm")))

    /** The two formats are not interchangeable, and Android 8 takes none. */
    @Test
    fun eachAndroidVersionGetsItsOwnFormat() {
        val release = arrayOf(apk, asset("AerioTV-1.dm"), asset("AerioTV-1.dm-android9"))
        for (sdk in 31..36) assertEquals("https://example.test/AerioTV-1.dm", profileOf(*release, sdk = sdk))
        for (sdk in 28..30) assertEquals("https://example.test/AerioTV-1.dm-android9", profileOf(*release, sdk = sdk))
        for (sdk in 26..27) assertEquals("", profileOf(*release, sdk = sdk))
        // A release from before the second file: as it was, and never the wrong format.
        assertEquals("", profileOf(apk, asset("AerioTV-1.dm"), sdk = 28))
    }

    /** An updater from before the second file takes the only asset ending in .dm. */
    @Test
    fun olderUpdatersStillFindTheirs() =
        assertEquals(1, listOf("AerioTV-1.dm", "AerioTV-1.dm-android9").count { it.endsWith(".dm", ignoreCase = true) })

    @Test
    fun anUnusableProfileIsLeftOut() {
        assertEquals("", profileOf(apk))
        assertEquals("", profileOf(apk, asset("a.dm", size = 0)))
        assertEquals("", profileOf(apk, asset("a.dm", size = 50_000_000)))
        assertEquals("", profileOf(apk, asset("a.dm", state = "starter")))
        assertEquals("", profileOf(apk, asset("a.dm", scheme = "http")))
        assertEquals("", profileOf(apk, asset("a.dm"), asset("b.dm")))
    }

    @Test
    fun aProfileAloneIsNotAnUpdate() =
        assertEquals(UpdateChecker.Outcome.NotReady, offer(asset("AerioTV-1.dm")))
}
