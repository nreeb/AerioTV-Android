package com.aeriotv.android.core.playback

import com.aeriotv.android.core.preferences.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the surround Audio Sync offset ([AudioSyncOffset.surroundMs]) across
 * launches while Surround Sound Passthrough is on. That offset applies only
 * to channels whose 5.1 sound goes out as a bitstream: the receiver or
 * soundbar decodes those with its own fixed delay, which Android reports as
 * zero, so the value the user sets once fits every such channel. Stereo
 * channels are decoded in-app and keep their own session-only value.
 * Turning passthrough off resets the surround offset to 0 and forgets it.
 */
@Singleton
class AudioSyncMemory @Inject constructor(
    private val prefs: AppPreferences,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    @Volatile private var started = false

    fun start() {
        if (started) return
        started = true
        scope.launch {
            var passthroughBefore: Boolean? = null
            combine(
                prefs.audioPassthroughEnabled.distinctUntilChanged(),
                prefs.audioSyncOffsetMs.distinctUntilChanged(),
                AudioSyncOffset.surround,
            ) { on, saved, current -> Triple(on, saved, current) }
                .collect { (on, saved, current) ->
                    val action = AudioSyncMemoryPolicy.next(passthroughBefore, on, saved, current)
                    passthroughBefore = on
                    when (action) {
                        is AudioSyncMemoryPolicy.Action.Restore -> {
                            android.util.Log.i(TAG, "restoring saved audio sync ${action.ms} ms (passthrough on)")
                            AudioSyncOffset.surroundMs = action.ms
                        }
                        is AudioSyncMemoryPolicy.Action.Save -> prefs.setAudioSyncOffsetMs(action.ms)
                        AudioSyncMemoryPolicy.Action.Reset -> {
                            android.util.Log.i(TAG, "passthrough off: audio sync reset to 0 and forgotten")
                            AudioSyncOffset.surroundMs = 0L
                            prefs.setAudioSyncOffsetMs(0L)
                        }
                        AudioSyncMemoryPolicy.Action.None -> Unit
                    }
                }
        }
    }

    private companion object {
        const val TAG = "AudioSyncMemory"
    }
}

/** What [AudioSyncMemory] does with one (passthrough, saved, current) state. */
internal object AudioSyncMemoryPolicy {
    sealed interface Action {
        /** Launch with passthrough on: put the saved offset back. */
        data class Restore(val ms: Long) : Action
        /** Passthrough on and the offset changed: keep it. */
        data class Save(val ms: Long) : Action
        /** Passthrough just turned off: back to 0, nothing kept. */
        data object Reset : Action
        data object None : Action
    }

    /**
     * [passthroughBefore] is null for the first state after launch.
     * [savedMs] is the kept offset, [currentMs] the one playing now.
     */
    fun next(passthroughBefore: Boolean?, passthroughOn: Boolean, savedMs: Long, currentMs: Long): Action = when {
        passthroughBefore == null ->
            if (passthroughOn && savedMs != currentMs) Action.Restore(savedMs) else Action.None
        passthroughBefore && !passthroughOn -> Action.Reset
        passthroughOn && currentMs != savedMs -> Action.Save(currentMs)
        else -> Action.None
    }
}
