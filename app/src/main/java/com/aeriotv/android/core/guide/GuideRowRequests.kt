package com.aeriotv.android.core.guide

import java.util.concurrent.ConcurrentHashMap

/**
 * Channels whose programs someone is waiting for while the player is on screen, by guide key: the
 * one being watched, and those shown in the player's channel list. The launch guide load reads
 * these even while it otherwise waits for playback to end.
 */
object GuideRowRequests {
    @Volatile
    var playing: String? = null

    private val asked: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun ask(key: String) {
        asked.add(key)
    }

    fun wanted(): List<String> = listOfNotNull(playing) + asked

    fun answered(keys: Collection<String>) {
        keys.forEach(asked::remove)
    }
}
