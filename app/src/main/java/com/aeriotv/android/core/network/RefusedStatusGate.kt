package com.aeriotv.android.core.network

import java.util.concurrent.ConcurrentHashMap

/**
 * Remembers that /proxy/ts/status refuses a key, so the player stops asking. Dispatcharr allows
 * that endpoint to admins only; for any other account every read was a 401/403, a key check and a
 * "enter a new key" warning, every 12 s for as long as a channel played (measured 2026-12-14).
 *
 * The memory is per playlist and key, so a new key asks again. It lasts until the app restarts.
 */
object RefusedStatusGate {
    private val refusals = ConcurrentHashMap<String, Int>()

    fun isRefused(playlistId: String, apiKey: String): Boolean =
        (refusals[slot(playlistId, apiKey)] ?: 0) >= REFUSALS_TO_STOP

    fun noteAnswered(playlistId: String, apiKey: String) {
        refusals.remove(slot(playlistId, apiKey))
    }

    /**
     * Counts only a refusal of the endpoint: a rejected key is the key recovery's business.
     * True when this refusal is the one that stops the asking.
     */
    fun noteFailure(playlistId: String, apiKey: String, error: Throwable): Boolean {
        if (error !is DispatcharrError.Unauthorized || error is DispatcharrError.KeyRejected) return false
        return refusals.merge(slot(playlistId, apiKey), 1, Int::plus) == REFUSALS_TO_STOP
    }

    private fun slot(playlistId: String, apiKey: String) = "$playlistId|$apiKey"

    /** More than one, so a single refusal from a proxy hiccup does not switch the feature off. */
    private const val REFUSALS_TO_STOP = 3
}
