package com.aeriotv.android.feature.livetv.grid

/**
 * When a channel logo that failed to load is asked for again.
 *
 * Why (2026-12-28): a failed logo stayed blank until the guide was left and opened again. The
 * pictures of the day's games are made on request and can take longer than the server waits, so
 * one slow moment left them blank all evening.
 *
 * The waits grow and then stop, because a playlist can hold many logos that no longer exist.
 * Opening the guide again starts over ([clear]). Pure bookkeeping, main thread only, like
 * [GuideLogoCache].
 */
internal class GuideLogoRetries(private val waitsMs: List<Long> = WAITS_MS) {
    private class Failure(val count: Int, val dueAt: Long?)

    private val failures = HashMap<String, Failure>()

    /** [url] failed at [now]. Returns how long to wait before [takeDue] hands it back, null = not again. */
    fun failed(url: String, now: Long): Long? {
        val count = failures[url]?.count ?: 0
        val wait = waitsMs.getOrNull(count)
        failures[url] = Failure(count + 1, wait?.let { now + it })
        return wait
    }

    /** The logos whose wait is over at [now], each handed back once per failure. */
    fun takeDue(now: Long): List<String> {
        val due = failures.filterValues { it.dueAt != null && it.dueAt <= now }
        for ((url, failure) in due) failures[url] = Failure(failure.count, null)
        return due.keys.toList()
    }

    /** [url] loaded, or is no longer kept. */
    fun forget(url: String) {
        failures.remove(url)
    }

    fun clear() = failures.clear()

    companion object {
        val WAITS_MS = listOf(15_000L, 60_000L, 5 * 60_000L, 15 * 60_000L)
    }
}
