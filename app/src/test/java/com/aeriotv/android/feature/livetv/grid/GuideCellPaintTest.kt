package com.aeriotv.android.feature.livetv.grid

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A translucent tile fill becomes the one opaque color the viewer saw when it
 * was blended over the screen background.
 */
class GuideCellPaintTest {

    private val background = Color(0xFF0E1116)

    /** What the GPU did before: source over, per 8 bit channel. */
    private fun blended(fill: Color, over: Color): Int {
        val a = fill.alpha
        fun ch(f: Float, b: Float) = Math.round((f * a + b * (1f - a)) * 255f)
        return (0xFF shl 24) or (ch(fill.red, over.red) shl 16) or (ch(fill.green, over.green) shl 8) or ch(fill.blue, over.blue)
    }

    private fun assertSameColor(expected: Int, actual: Int) {
        for (shift in intArrayOf(24, 16, 8, 0)) {
            val e = (expected ushr shift) and 0xFF
            val a = (actual ushr shift) and 0xFF
            assertTrue("channel at $shift: $e vs $a", Math.abs(e - a) <= 1)
        }
    }

    @Test fun anOpaqueFillIsLeftAlone() {
        val cell = Color(0xFF283039)
        assertEquals(cell, GuideCellPaint.flatten(cell, background))
    }

    @Test fun aTintBecomesTheColorItBlendedTo() {
        val fills = listOf(
            Color.White.copy(alpha = 0.05f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.03f),
            Color(0xFF2E86DE).copy(alpha = 0.22f),
            Color(0xFFE74C3C).copy(alpha = 0.55f),
        )
        for (fill in fills) {
            val flat = GuideCellPaint.flatten(fill, background)
            assertTrue(GuideCellPaint.isOpaque(flat))
            assertSameColor(blended(fill, background), flat.toArgb())
        }
    }

    @Test fun theElapsedShadeOverACellIsOneColor() {
        val cell = Color(0xFF283039)
        val shade = Color.Black.copy(alpha = 0.22f)
        val flat = GuideCellPaint.flatten(shade, cell)
        assertTrue(GuideCellPaint.isOpaque(flat))
        assertSameColor(blended(shade, cell), flat.toArgb())
    }

    @Test fun aTintOverATintOverTheBackgroundIsStillOneColor() {
        val tint = Color(0xFF2E86DE).copy(alpha = 0.35f)
        val cell = GuideCellPaint.flatten(tint, background)
        val shade = Color.Black.copy(alpha = 0.22f)
        val expected = blended(shade, Color(blended(tint, background)))
        assertSameColor(expected, GuideCellPaint.flatten(shade, cell).toArgb())
    }

    @Test fun aBackdropThatIsNotOpaqueIsNotGuessedAt() {
        val fill = Color.White.copy(alpha = 0.05f)
        val flat = GuideCellPaint.flatten(fill, background.copy(alpha = 0.5f))
        assertEquals(fill, flat)
        assertFalse(GuideCellPaint.isOpaque(flat))
    }
}
