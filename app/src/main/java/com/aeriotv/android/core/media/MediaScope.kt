package com.aeriotv.android.core.media

import com.aeriotv.android.core.profiles.ProfileScope
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Whose media server sign-in is in use. Off, every AerioTV profile shares the one sign-in, which is
 * the default profile's. On, each non-default profile has its own, kept under its own keys, and the
 * default profile keeps the keys it always had, so turning this on moves nothing.
 */
object MediaScope {
    private val _perProfile = MutableStateFlow(false)

    /** Mirrors the setting; set by [MediaServerStore] when it is read or changed. */
    val perProfile: StateFlow<Boolean> = _perProfile

    fun setPerProfile(on: Boolean) { _perProfile.value = on }

    /** The key suffix for [token] ("" for the default profile): none unless each profile has its own. */
    fun suffix(perProfile: Boolean, token: String): String =
        if (perProfile && token.isNotEmpty()) "@prof:$token" else ""

    /** The suffix for whoever is asking now. */
    fun suffixNow(): String = suffix(_perProfile.value, ProfileScope.current())

    /** Emits again whenever the setting or the active profile changes, so a store re-reads its own keys. */
    val changes: Flow<String> =
        combine(_perProfile, ProfileScope.token) { on, token -> suffix(on, token) }.distinctUntilChanged()

    fun stringKey(base: String, suffix: String = suffixNow()) = stringPreferencesKey(base + suffix)
    fun boolKey(base: String, suffix: String = suffixNow()) = booleanPreferencesKey(base + suffix)
    fun setKey(base: String, suffix: String = suffixNow()) = stringSetPreferencesKey(base + suffix)

    /** Whether the signed-in account is this profile's own, so its watching may be reported to it. */
    fun reportsForCurrent(): Boolean = ProfileScope.current().isEmpty() || _perProfile.value
}
