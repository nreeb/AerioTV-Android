package com.aeriotv.android.feature.player

import com.aeriotv.android.core.data.EPGProgramme
import com.aeriotv.android.core.data.ProgramInfoTarget
import com.aeriotv.android.core.data.toInfoTarget
import com.aeriotv.android.feature.playlist.nowPlaying

/**
 * The program on now, for anything that shows its times or records it. Null for
 * an empty guide slot, as for a channel with no entry at all: its times are the
 * guide window's, so the card said "53h 40m" and Record would run that long.
 */
internal fun List<EPGProgramme>.playerProgram(nowMs: Long = System.currentTimeMillis()): EPGProgramme? =
    nowPlaying(nowMs)?.takeUnless { it.isPlaceholder }

/** What Record from Now records: the program on now, or one hour when there is none or only an empty slot. */
internal fun recordNowTarget(
    program: EPGProgramme?,
    channelName: String,
    channelDispatcharrId: Int?,
    nowMs: Long = System.currentTimeMillis(),
): ProgramInfoTarget = program?.takeUnless { it.isPlaceholder }?.toInfoTarget(channelName, channelDispatcharrId)
    ?: ProgramInfoTarget(
        channelName = channelName,
        title = "$channelName live recording",
        startMillis = nowMs,
        endMillis = nowMs + 3_600_000L,
        description = "",
        category = "",
        channelDispatcharrId = channelDispatcharrId,
    )
