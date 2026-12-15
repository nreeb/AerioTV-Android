package com.aeriotv.android.core.di

import com.aeriotv.android.BuildConfig
import com.aeriotv.android.core.media.plex.KtorPlexTransport
import com.aeriotv.android.core.media.plex.PlexEndpoints
import com.aeriotv.android.core.media.plex.PlexTransport
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaServerModule {
    @Provides
    @Singleton
    fun plexTransport(transport: KtorPlexTransport): PlexTransport = transport

    @Provides
    fun plexEndpoints(): PlexEndpoints = PlexEndpoints(BuildConfig.PLEX_ACCOUNT_URL, BuildConfig.PLEX_RESOURCES_URL)
}
