package com.aeriotv.android.feature.main

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

/**
 * The tabs that stay composed while another one is shown.
 *
 * The player takes the whole main screen down, and Back composes it again. Every tab opened before
 * used to come back in that one frame, though only the shown one can be seen, and the guide could
 * not take the remote until all of them were built. Now [built] starts empty, the shown tab is
 * added as before, and the others stay in [waiting] until the remote has been left alone for a while.
 */
internal class KeptTabs(opened: List<AppTab> = emptyList()) {
    /** Composed now, or about to be. */
    val built = mutableStateListOf<AppTab>()
    private val waiting = opened.toMutableList()

    /** The next tab to bring back, or null when none is left. A tab the user has opened by then needs nothing. */
    fun next(): AppTab? {
        waiting.removeAll { it in built }
        return waiting.firstOrNull()
    }

    /** What the next Back finds: a tab that has not come back yet still counts as opened. */
    fun opened(): List<AppTab> = (built + waiting).distinct()

    companion object {
        /** Quiet time on the remote before a hidden tab is built, and between two of them. */
        const val QUIET_MS = 2_000L

        /** How long to wait still, 0 when the remote has been quiet long enough. */
        fun quietLeft(now: Long, arrivedAt: Long, lastKeyAt: Long): Long =
            (maxOf(arrivedAt, lastKeyAt) + QUIET_MS - now).coerceAtLeast(0L)

        val Saver: Saver<KeptTabs, Any> = listSaver(
            save = { it.opened().map { tab -> tab.name } },
            restore = { names -> KeptTabs(names.mapNotNull { n -> AppTab.entries.firstOrNull { it.name == n } }) },
        )
    }
}
