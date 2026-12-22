package com.aeriotv.android.feature.main

import com.aeriotv.android.feature.player.ExoWindowState

/**
 * When the TV shell has to paint its own full-screen background.
 *
 * The activity's root Surface already fills the window with the theme
 * background, so a second full-screen fill of the same color under the tab
 * content is overdraw on every frame (Chromecast HD, 2026-12-22: the guide's
 * GPU step is fill-rate bound). The one thing that can sit between the two is
 * the live player window, which is declared under the NavHost: black and
 * full-screen while a channel plays fullscreen, and a black tile rect while a
 * Multiview tile holds it. In those modes the shell still paints, so a route
 * fade to or from the player looks exactly as it did. Hidden is zero-size and
 * the corner mini floats above the NavHost, so neither needs covering.
 */
internal object ShellBackdrop {
    fun paintsOwnBackground(mode: ExoWindowState.Mode): Boolean = when (mode) {
        ExoWindowState.Mode.Fullscreen, ExoWindowState.Mode.Tile -> true
        ExoWindowState.Mode.Hidden, ExoWindowState.Mode.Mini -> false
    }
}
