package com.aeriotv.android.core.update

/**
 * GitHub self-update eligibility (GH #152). The decision is the APK SIGNER:
 * an install signed with the release key it was built with
 * (BuildConfig.UPDATE_SIGNER_SHA256) can take GitHub APKs, and
 * anything else (Play App Signing deliveries, debug builds) cannot. The
 * installer package is deliberately not an input to the decision: a
 * GitHub-signed APK provisioned with `adb install -i com.android.vending`
 * reports the Play Store as installer but can only be updated by a
 * GitHub-signed APK, while a real Play install never carries the GitHub
 * signer. [installer] is accepted so the call site and tests state that.
 */
object UpdaterGate {
    @Suppress("UNUSED_PARAMETER")
    fun isEligible(
        updaterEnabledInFlavor: Boolean,
        installer: String?,
        signerSha256: Set<String>,
        releaseSignerSha256: String,
    ): Boolean =
        updaterEnabledInFlavor && releaseSignerSha256.lowercase() in signerSha256.map { it.lowercase() }
}
