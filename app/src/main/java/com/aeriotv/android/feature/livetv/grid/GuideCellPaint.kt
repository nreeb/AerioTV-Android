package com.aeriotv.android.feature.livetv.grid

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * Fill colors for the grid's draw pass, worked out so each pixel of a tile is
 * painted once.
 *
 * Many cell fills are a translucent tint (a category color, the focus white,
 * a placeholder) meant to be seen over the screen background, and the
 * Broadcast style lays a translucent shade over the elapsed part of the airing
 * program. Drawn as they are, the GPU reads the pixel back and blends for each
 * one. The screen under the grid is one known opaque color, so the same
 * picture comes from one opaque color mixed here (Chromecast HD, 2026-12-22:
 * the guide's GPU step is fill-rate bound).
 */
internal object GuideCellPaint {

    /**
     * The opaque color that looks the same as [fill] drawn over [backdrop].
     * An opaque [fill] is returned as it is. A [backdrop] that is not opaque
     * cannot stand for what is on screen, so [fill] is returned unchanged and
     * the caller blends as before.
     */
    fun flatten(fill: Color, backdrop: Color): Color = when {
        fill.alpha >= 1f -> fill
        backdrop.alpha < 1f -> fill
        else -> fill.compositeOver(backdrop)
    }

    /** True when [color] hides whatever is under it. */
    fun isOpaque(color: Color): Boolean = color.alpha >= 1f
}
