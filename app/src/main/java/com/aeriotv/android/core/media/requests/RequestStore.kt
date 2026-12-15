package com.aeriotv.android.core.media.requests

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.requestDataStore: DataStore<Preferences> by preferencesDataStore(name = "aerio_requests")

/** The ready board and whether to tell the person when something arrives. */
@Singleton
class RequestStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    val board: Flow<ReadyBoard> = context.requestDataStore.data.map { decode(it[BOARD]) }.distinctUntilChanged()

    val notify: Flow<Boolean> = context.requestDataStore.data.map { it[NOTIFY] ?: true }.distinctUntilChanged()

    suspend fun setNotify(on: Boolean) {
        context.requestDataStore.edit { it[NOTIFY] = on }
    }

    suspend fun edit(change: (ReadyBoard) -> ReadyBoard) {
        context.requestDataStore.edit { it[BOARD] = json.encodeToString(ReadyBoard.serializer(), change(decode(it[BOARD]))) }
    }

    suspend fun clearBoard() {
        context.requestDataStore.edit { it.remove(BOARD) }
    }

    private fun decode(text: String?): ReadyBoard =
        text?.let { runCatching { json.decodeFromString(ReadyBoard.serializer(), it) }.getOrNull() } ?: ReadyBoard()

    private companion object {
        val BOARD = stringPreferencesKey("ready_board")
        val NOTIFY = booleanPreferencesKey("notify_ready")
    }
}
