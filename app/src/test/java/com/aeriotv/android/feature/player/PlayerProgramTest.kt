package com.aeriotv.android.feature.player

import com.aeriotv.android.core.data.EPGProgramme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerProgramTest {

    private val now = 1_000_000_000L
    private val hour = 3_600_000L

    @Test
    fun `a real program is shown`() {
        val program = EPGProgramme(
            channelId = "a", title = "News", description = "",
            startMillis = now - hour, endMillis = now + hour, category = "",
        )
        assertEquals(program, listOf(program).playerProgram(now))
    }

    @Test
    fun `an empty guide slot is not a program`() {
        val slot = program(isPlaceholder = true)
        assertNull(listOf(slot).playerProgram(now))
    }

    private fun program(isPlaceholder: Boolean) = EPGProgramme(
        channelId = "a", title = "Channel 5", description = "",
        startMillis = now - hour, endMillis = now + 53 * hour, category = "", isPlaceholder = isPlaceholder,
    )
}
