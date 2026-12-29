package com.aeriotv.android.feature.livetv

import com.aeriotv.android.core.sync.dsync.DsyncLimits

/**
 * [order] as the user just left it, plus the groups of the [saved] order that were not on screen:
 * hidden ones, and ones without channels today. Each goes back behind the group it followed.
 *
 * Why (2026-12-28): a day's sports groups come and go. Saving stored only the groups of that
 * moment, so a league without games lost its place and came back at the bottom.
 *
 * Past [limit], what the sync format has room for, the last of the absent ones are dropped.
 */
fun keepAbsentGroups(saved: List<String>, order: List<String>, limit: Int = DsyncLimits.GROUP_NAMES): List<String> {
    val result = order.distinct().toMutableList()
    val shown = result.toSet()
    var previous: String? = null
    for (name in saved.distinct()) {
        if (name !in shown) result.add(previous?.let { result.indexOf(it) + 1 } ?: 0, name)
        previous = name
    }
    var i = result.lastIndex
    while (result.size > limit && i >= 0) {
        if (result[i] !in shown) result.removeAt(i)
        i--
    }
    return result
}
