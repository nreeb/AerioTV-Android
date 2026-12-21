package com.aeriotv.android.core.update

import com.aeriotv.android.BuildConfig

/**
 * The version a person is shown. Every release has the same version code, so that number says
 * nothing about which one is installed: a release is named by its build number, as on GitHub.
 */
object AppVersion {
    /** "0.5.15-87" for a release, "0.5.15 (75)" for a build made on a computer. */
    val label: String = label(BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER, BuildConfig.VERSION_CODE)

    fun label(versionName: String, buildNumber: Int, versionCode: Int): String =
        if (buildNumber > 0) "$versionName-$buildNumber" else "$versionName ($versionCode)"
}
