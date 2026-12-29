package com.aeriotv.android.feature.ondemand

/**
 * When reading the whole library again goes ahead of playback and of the other launch work.
 *
 * The read walks every title. On a Sony TV with 127,000 movies it took 50 s beside a channel that
 * had just been opened (2026-12-28), while the player stalled 7 times. So it waits while anything
 * plays, and is stopped when playback starts (LaunchQueue), unless a screen that lists the library
 * is open: then someone is waiting for it.
 */
internal object LibraryBuildHold {
    /** Passing over a tab opens its page; only staying on it asks for the list. */
    const val VISIT_MS = 2_000L

    /** [shownForMs]: how long a library page has been on screen, or null when none is. */
    fun wanted(shownForMs: Long?, pickerOpen: Boolean): Boolean =
        pickerOpen || (shownForMs != null && shownForMs >= VISIT_MS)
}
