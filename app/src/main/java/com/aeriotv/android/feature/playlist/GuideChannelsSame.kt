package com.aeriotv.android.feature.playlist

import com.aeriotv.android.core.data.M3UChannel

/**
 * Whether a refreshed channel list is the list the guide already shows.
 *
 * The compare walks every channel and, for a list restored from the snapshot cache, copies each
 * one (the cache drops [M3UChannel.rawAttributes]), so it is not for the main thread: it ran
 * there after every launch refresh, over 7,799 channels on a TV.
 */
internal object GuideChannelsSame {
    /**
     * True when [new] has the same ids in the same order as [old] and every field the guide
     * reads is equal. [M3UChannel.rawAttributes] is not compared: it is write-only at parse
     * time and absent from a cached list, so a plain data-class compare called every background
     * refresh over a cached paint "changed" and reinstalled every guide row (Streamer
     * 2026-10-27). An empty list is never "the same" as another empty list: there is nothing
     * painted to keep.
     */
    fun same(old: List<M3UChannel>, new: List<M3UChannel>): Boolean {
        if (old === new) return true
        if (old.size != new.size || old.isEmpty()) return false
        val a = old.iterator()
        val b = new.iterator()
        while (a.hasNext() && b.hasNext()) {
            val x = a.next()
            val y = b.next()
            if (x != y && x != y.copy(rawAttributes = x.rawAttributes)) return false
        }
        return true
    }
}
