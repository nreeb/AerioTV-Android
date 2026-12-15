package com.aeriotv.android.core.media.seerr

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aeriotv.android.core.security.CredentialCipher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.seerrDataStore: DataStore<Preferences> by preferencesDataStore(name = "aerio_seerr")

/** [session] is null when the sign-in has ended and has to be done again. */
data class SeerrSetup(val baseUrl: String, val session: String?)

/** The request server on this device. Address and sign-in are encrypted at rest. */
@Singleton
class SeerrStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cipher: CredentialCipher,
) {
    val setup: Flow<SeerrSetup?> = context.seerrDataStore.data.map { prefs ->
        val url = cipher.decrypt(prefs[URL]) ?: return@map null
        SeerrSetup(url, cipher.decrypt(prefs[SESSION]))
    }.distinctUntilChanged().flowOn(Dispatchers.IO)

    suspend fun connect(baseUrl: String, session: String) {
        context.seerrDataStore.edit {
            it[URL] = cipher.encrypt(baseUrl).orEmpty()
            it[SESSION] = cipher.encrypt(session).orEmpty()
        }
    }

    suspend fun endSession() {
        context.seerrDataStore.edit { it.remove(SESSION) }
    }

    suspend fun disconnect() {
        context.seerrDataStore.edit { it.clear() }
    }

    private companion object {
        val URL = stringPreferencesKey("seerr_url")
        val SESSION = stringPreferencesKey("seerr_session")
    }
}
