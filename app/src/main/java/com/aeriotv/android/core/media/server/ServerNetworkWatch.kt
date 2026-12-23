package com.aeriotv.android.core.media.server

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import com.aeriotv.android.core.media.MediaServerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tells the media server connections when the device moves to another network (Wi-Fi to mobile
 * data, a VPN going up or down). A server keeps the address that last answered, and without this a
 * phone that left home kept asking the home address, each poster, page and report waiting out its
 * own timeout. It makes no request itself and needs no permission.
 */
@Singleton
class ServerNetworkWatch @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: dagger.Lazy<MediaServerRepository>,
) {
    private var started = false

    @Synchronized
    fun start() {
        if (started) return
        started = true
        runCatching {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            manager?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = changed()
                override fun onLost(network: Network) = changed()
            })
        }.onFailure { Log.w(TAG, "network watch not started: ${it.javaClass.simpleName}") }
    }

    /** Nothing has asked for a server yet (nobody signed in, or just launched): nothing is built for this. */
    internal fun changed() {
        if (MediaServerRepository.built) repository.get().networkChanged()
    }

    private companion object {
        const val TAG = "ServerNetworkWatch"
    }
}
