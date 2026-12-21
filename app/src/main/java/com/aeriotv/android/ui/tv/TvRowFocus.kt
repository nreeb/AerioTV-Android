package com.aeriotv.android.ui.tv

import androidx.compose.foundation.focusGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester

/** One row of a page of stacked rows. [entry] goes on the item the row should be entered at. */
class TvFocusRow {
    internal val group = FocusRequester()
    val entry = FocusRequester()
}

/**
 * Makes D-pad Up and Down go to the neighbouring row, whatever the column.
 *
 * Compose's own search prefers something straight below (or above) the focused item, so a short row
 * is skipped when it does not reach that far across: Down from the third button of a show's page
 * passed the season pills for the episode cards. [up] and [down] name the neighbours; null leaves
 * that direction to the normal search. So does a neighbour that is not on screen (its request
 * fails), which is why this redirects on exit instead of setting `up` / `down`: those swallow the
 * key when the target is detached.
 */
fun Modifier.tvFocusRow(row: TvFocusRow, up: TvFocusRow? = null, down: TvFocusRow? = null): Modifier = this
    .focusRequester(row.group)
    // focusProperties must precede focusGroup to apply to the group.
    .focusProperties {
        onEnter = { row.entry.tryRequest() }
        onExit = {
            when (requestedFocusDirection) {
                FocusDirection.Up -> up?.group?.tryRequest()
                FocusDirection.Down -> down?.group?.tryRequest()
                else -> Unit
            }
        }
    }
    .focusGroup()

/** A requester that is attached to nothing throws; here that only means "no such item". */
private fun FocusRequester.tryRequest() {
    runCatching { requestFocus() }
}
