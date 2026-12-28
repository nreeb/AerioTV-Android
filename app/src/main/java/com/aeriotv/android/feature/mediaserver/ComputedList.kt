package com.aeriotv.android.feature.mediaserver

/**
 * A list whose items are worked out when read, over a library that may be read from the database.
 *
 * Compared by identity, like `VodWindowList`: the usual list equals, hashCode and toString walk
 * every item, so Compose comparing two of these after a media server sync read 53,000 titles on
 * the main thread and froze a TV for 16 s (2026-12-28).
 */
internal class ComputedList<T>(override val size: Int, private val item: (Int) -> T) : AbstractList<T>() {
    override fun get(index: Int): T = item(index)
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
    override fun toString(): String = "ComputedList($size)"
}
