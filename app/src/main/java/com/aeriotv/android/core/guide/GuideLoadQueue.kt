package com.aeriotv.android.core.guide

/**
 * The order the rest of the launch guide is read in: the rows on screen first,
 * then everything else in [keys] order. Each key is handed out once.
 */
class GuideLoadQueue(keys: List<String>, loaded: Collection<String> = emptyList()) {
    private val pending = LinkedHashSet(keys).apply { removeAll(loaded.toHashSet()) }

    val isEmpty: Boolean get() = pending.isEmpty()

    fun holdsAny(keys: Collection<String>): Boolean = keys.any { it in pending }

    /** Gives back keys whose read was stopped; they are read first when it goes on. */
    fun putBack(keys: List<String>) {
        val rest = pending.toList()
        pending.clear()
        pending.addAll(keys)
        pending.addAll(rest)
    }

    /** The waiting rows in [visible], else the next [chunk] in order. */
    fun next(visible: List<String>, chunk: Int): List<String> {
        val onScreen = visible.filter { it in pending }.distinct()
        val out = onScreen.ifEmpty { pending.asSequence().take(chunk).toList() }
        pending.removeAll(out.toHashSet())
        return out
    }
}
