package com.aeriotv.android.core.debug

import com.aeriotv.android.core.debug.FreezeLog.MainUse
import org.junit.Assert.assertEquals
import org.junit.Test

class FreezeLogTest {
    private fun frame(cls: String, line: Int) = StackTraceElement(cls, "run", "SourceFile", line)

    @Test
    fun readsTheKernelsNumbersPastANameWithSpaces() {
        val stat = "29222 (aerio tv (x)) S 1 1 0 0 -1 1077952832 214770 768 5291 0 6251 635 4 1 10 -10 90 0 1"
        assertEquals(MainUse(68_860, 18_462, 5_291), MainUse.parse(stat, "65413379789 18462108251 85207\n", 100))
    }

    @Test
    fun theSummaryIsWhatTheFreezeUsed() {
        assertEquals(
            "13562 ms: computing 400 ms, waiting for a processor 162 ms, memory pages read from storage 900",
            FreezeLog.summary(13_562, MainUse(1_000, 100, 5), MainUse(1_400, 262, 905)),
        )
        assertEquals("2100 ms", FreezeLog.summary(2_100, null, null))
    }

    @Test
    fun theAppsOwnCallsAreNamedHoweverDeepTheyLie() {
        val stack = Array(40) { if (it == 35) frame("com.aeriotv.android.Page", 7) else frame("androidx.Compose", it) }
        assertEquals("androidx.Compose.run:0 < androidx.Compose.run:1 < com.aeriotv.android.Page.run:7", FreezeLog.describe(stack, 2))
    }
}
