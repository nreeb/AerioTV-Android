package com.aeriotv.android.e2e

import com.aeriotv.android.core.data.repository.PlaylistRepository
import com.aeriotv.android.core.media.MediaServerRepository
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.preferences.AppPreferences
import com.aeriotv.android.core.preferences.HiddenTitlesStore
import com.aeriotv.android.core.preferences.WatchlistStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Debug builds only. Lets the on-device end-to-end tests (app/src/androidTest) set the app up
 * through its own repositories before the first screen opens: a playlist, the Plex sign-in and the
 * request server, all pointed at the fake servers. Release builds do not contain it.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface E2eEntryPoint {
    fun playlists(): PlaylistRepository
    fun mediaServer(): MediaServerRepository
    fun seerr(): SeerrRepository
    fun preferences(): AppPreferences
    fun watchlist(): WatchlistStore
    fun hiddenTitles(): HiddenTitlesStore
}
