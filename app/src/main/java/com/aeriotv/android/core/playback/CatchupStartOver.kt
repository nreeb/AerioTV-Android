package com.aeriotv.android.core.playback

/**
 * "Play from Beginning" on a catch-up program with a saved position. The saved position is not
 * removed when the button is pressed: a mini player still showing the same program would save its
 * own position again as it closes. Instead the player that opens next finds no saved position,
 * once, and from then on the program resumes as usual.
 *
 * The menu asks ([request]), every catch-up start passes [opening], and the player takes the answer
 * ([take]). A plain Watch passes [opening] too, so a request whose player never came (the program
 * could not be opened, or the question where to play was canceled) does not reach a later Watch.
 */
object CatchupStartOver {
    private var asked: String? = null
    private var pending: String? = null

    /** [key] is [CatchupResumeStore.key]. */
    @Synchronized
    fun request(key: String) {
        asked = key
    }

    /** A catch-up program is about to open, asked for from its start or not. */
    @Synchronized
    fun opening(key: String) {
        pending = key.takeIf { asked == key }
        asked = null
    }

    /** True once for the program asked for. Any other program opening drops the request. */
    @Synchronized
    fun take(key: String): Boolean {
        val mine = pending == key
        pending = null
        return mine
    }
}
