package com.aeriotv.android.ui.tv

import androidx.compose.foundation.focusGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties

/**
 * On a row of a page of stacked rows: Up and Down go to the row next to it, whatever the column.
 * The normal search prefers something straight above or below, so it passes a short row that does
 * not reach that far across. A neighbour that is not on screen leaves the key to that search, which
 * is why this redirects on exit: `up` and `down` swallow the key when their target is missing.
 */
fun Modifier.tvRowNeighbours(up: FocusRequester? = null, down: FocusRequester? = null): Modifier = this
    // Must come before focusGroup to apply to the group.
    .focusProperties {
        onExit = {
            val next = when (requestedFocusDirection) {
                FocusDirection.Up -> up
                FocusDirection.Down -> down
                else -> null
            }
            if (next != null) runCatching { next.requestFocus() }
        }
    }
    .focusGroup()
