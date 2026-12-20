package com.aeriotv.android.core.playback

import com.aeriotv.android.core.playback.AudioSyncMemoryPolicy.Action
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioSyncMemoryPolicyTest {

    private fun next(before: Boolean?, on: Boolean, saved: Long, current: Long) =
        AudioSyncMemoryPolicy.next(before, on, saved, current)

    @Test fun `launch with passthrough on restores the saved offset`() =
        assertEquals(Action.Restore(150L), next(null, on = true, saved = 150L, current = 0L))

    @Test fun `launch with passthrough on and nothing saved does nothing`() =
        assertEquals(Action.None, next(null, on = true, saved = 0L, current = 0L))

    @Test fun `launch with passthrough off never restores`() =
        assertEquals(Action.None, next(null, on = false, saved = 150L, current = 0L))

    @Test fun `the state right after a restore saves nothing`() =
        assertEquals(Action.None, next(true, on = true, saved = 150L, current = 150L))

    @Test fun `moving the slider with passthrough on saves it`() =
        assertEquals(Action.Save(-200L), next(true, on = true, saved = 150L, current = -200L))

    @Test fun `setting it back to zero with passthrough on saves zero`() =
        assertEquals(Action.Save(0L), next(true, on = true, saved = 150L, current = 0L))

    @Test fun `moving the slider with passthrough off is session only`() =
        assertEquals(Action.None, next(false, on = false, saved = 0L, current = 300L))

    @Test fun `turning passthrough off resets and forgets`() =
        assertEquals(Action.Reset, next(true, on = false, saved = 150L, current = 150L))

    @Test fun `after the reset nothing more happens`() =
        assertEquals(Action.None, next(false, on = false, saved = 0L, current = 0L))

    @Test fun `turning passthrough on keeps the offset already set this session`() =
        assertEquals(Action.Save(300L), next(false, on = true, saved = 0L, current = 300L))

    @Test fun `turning passthrough on with no offset saves nothing`() =
        assertEquals(Action.None, next(false, on = true, saved = 0L, current = 0L))
}
