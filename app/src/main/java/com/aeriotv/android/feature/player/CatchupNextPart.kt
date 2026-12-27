package com.aeriotv.android.feature.player

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.media3.common.Player
import com.aeriotv.android.core.playback.AiringCatchup

/**
 * Watch from Start: when the stream ends where the provider's archive ended, asks for the program
 * from there again ([AiringCatchup.Continuation]) and says what the still picture is waiting for.
 * Both players run it once a second.
 */
internal class CatchupNextPart(
    private val context: Context,
    private val key: String,
    private val startMs: Long,
    private val endMs: Long,
) {
    private val rule = AiringCatchup.Continuation()
    private var told = false

    /**
     * True when the ended stream is not the end of the program, so its saved position stays.
     * [busy]: a new session is being made already. A paused player asks for nothing.
     */
    fun tick(player: Player?, positionMs: Long, busy: Boolean, ask: (Long) -> Unit): Boolean {
        val now = System.currentTimeMillis()
        if (!AiringCatchup.watchedWhileOn(key, endMs, now)) return false
        if (player == null || player.playbackState != Player.STATE_ENDED) return false
        if (busy || !player.playWhenReady) return true
        when (rule.next(positionMs, startMs, endMs, now)) {
            AiringCatchup.Step.LEAVE -> return false
            AiringCatchup.Step.WAIT -> if (!told) {
                told = true
                say("Waiting for more of this program")
            }
            AiringCatchup.Step.ASK -> {
                told = false
                Log.i(TAG, "[CATCHUP] archive ended at ${positionMs / 1000}s while the program is on; asking for the next part")
                ask(positionMs)
            }
            AiringCatchup.Step.GIVE_UP -> {
                Log.w(TAG, "[CATCHUP] nothing after ${positionMs / 1000}s came, giving up")
                say("No more of this program is available yet")
            }
        }
        return true
    }

    private fun say(text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()

    private companion object {
        const val TAG = "CatchupNextPart"
    }
}
