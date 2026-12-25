package com.aeriotv.android.feature.player

import com.aeriotv.android.core.data.EPGProgramme
import com.aeriotv.android.feature.playlist.nowPlaying

/**
 * The program on now for the player's info card, timeline and Record. Null for
 * an empty guide slot, as for a channel with no entry at all: its times are the
 * guide window's, so the card said "53h 40m" and Record would run that long.
 */
internal fun List<EPGProgramme>.playerProgram(nowMs: Long = System.currentTimeMillis()): EPGProgramme? =
    nowPlaying(nowMs)?.takeUnless { it.isPlaceholder }
